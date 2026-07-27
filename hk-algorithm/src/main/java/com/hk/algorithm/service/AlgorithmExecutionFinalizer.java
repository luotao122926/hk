package com.hk.algorithm.service;

import com.hk.algorithm.completion.AlgorithmCompletionSenderRegistry;
import com.hk.algorithm.dispatch.AlgorithmDispatchStrategyRegistry;
import com.hk.algorithm.domain.AlgorithmExecutionArtifact;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmArtifactType;
import com.hk.algorithm.domain.enums.AlgorithmCompletionMode;
import com.hk.algorithm.domain.enums.AlgorithmDispatchMode;
import com.hk.algorithm.domain.enums.AlgorithmFileReadMode;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;
import com.hk.algorithm.domain.model.AlgorithmStatusFile;
import com.hk.algorithm.mapper.AlgorithmExecutionSlotMapper;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import com.hk.common.core.utils.uuid.IdUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 算法执行终态收口服务，统一保存文件制品、释放容量并发送完成事件。
 *
 * @author hk
 * @date 2026-07-27 20:10:00
 */
@Slf4j
@Service
public class AlgorithmExecutionFinalizer {
    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;
    /**
     * 算法文件制品服务。
     */
    private final AlgorithmArtifactService artifactService;
    /**
     * 算法容量槽数据访问接口。
     */
    private final AlgorithmExecutionSlotMapper slotMapper;
    /**
     * 当前节点算法进程注册表。
     */
    private final AlgorithmProcessRegistry processRegistry;
    /**
     * 完成事件发送策略注册中心。
     */
    private final AlgorithmCompletionSenderRegistry completionSenderRegistry;
    /**
     * 调度策略注册中心。
     */
    private final AlgorithmDispatchStrategyRegistry dispatchRegistry;

    /**
     * 创建算法执行终态收口服务。
     *
     * @param stateService 算法执行状态服务
     * @param artifactService 算法文件制品服务
     * @param slotMapper 算法容量槽数据访问接口
     * @param processRegistry 当前节点算法进程注册表
     * @param completionSenderRegistry 完成事件发送策略注册中心
     * @param dispatchRegistry 调度策略注册中心
     */
    public AlgorithmExecutionFinalizer(AlgorithmExecutionStateService stateService,
                                       AlgorithmArtifactService artifactService,
                                       AlgorithmExecutionSlotMapper slotMapper,
                                       AlgorithmProcessRegistry processRegistry,
                                       AlgorithmCompletionSenderRegistry completionSenderRegistry,
                                       AlgorithmDispatchStrategyRegistry dispatchRegistry) {
        this.stateService = stateService;
        this.artifactService = artifactService;
        this.slotMapper = slotMapper;
        this.processRegistry = processRegistry;
        this.completionSenderRegistry = completionSenderRegistry;
        this.dispatchRegistry = dispatchRegistry;
    }

    /**
     * 根据算法终态状态文件完成执行收口。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param statusFile 算法状态文件内容
     * @param resultCode 归一化算法结果编码
     */
    public void finalizeFromStatus(Long executionId,
                                   String claimToken,
                                   AlgorithmStatusFile statusFile,
                                   AlgorithmResultCode resultCode) {
        finalizeExecution(executionId, claimToken, statusFile, resultCode, statusFile.getMessage());
    }

    /**
     * 将未产生有效终态状态文件的任务收口为异常结果。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param errorMessage 异常说明
     */
    public void finalizeAbnormal(Long executionId, String claimToken, String errorMessage) {
        finalizeAbnormal(executionId, claimToken, AlgorithmResultCode.ABNORMAL_END, errorMessage);
    }

    /**
     * 使用指定结果编码收口异常执行任务。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param resultCode 归一化算法结果编码
     * @param errorMessage 异常说明
     */
    public void finalizeAbnormal(Long executionId,
                                 String claimToken,
                                 AlgorithmResultCode resultCode,
                                 String errorMessage) {
        finalizeExecution(executionId, claimToken, null, resultCode, errorMessage);
    }

    /**
     * 仅在租约仍然过期时将节点遗留任务收口为异常结果。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param errorMessage 异常说明
     */
    public void finalizeExpired(Long executionId, String claimToken, String errorMessage) {
        if (!stateService.beginFinalizingExpired(executionId, claimToken)) {
            return;
        }
        finalizeClaimedExecution(executionId, claimToken, null,
                AlgorithmResultCode.ABNORMAL_END, errorMessage);
    }

    /**
     * 以隔离令牌抢占终态收口权并完成全部收尾动作。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param statusFile 算法状态文件内容
     * @param resultCode 归一化算法结果编码
     * @param message 结果或异常说明
     */
    private void finalizeExecution(Long executionId,
                                   String claimToken,
                                   AlgorithmStatusFile statusFile,
                                   AlgorithmResultCode resultCode,
                                   String message) {
        if (!stateService.beginFinalizing(executionId, claimToken)) {
            return;
        }
        finalizeClaimedExecution(executionId, claimToken, statusFile, resultCode, message);
    }

    /**
     * 完成已经获得收口权的执行任务。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param statusFile 算法状态文件内容
     * @param resultCode 归一化算法结果编码
     * @param message 结果或异常说明
     */
    private void finalizeClaimedExecution(Long executionId,
                                          String claimToken,
                                          AlgorithmStatusFile statusFile,
                                          AlgorithmResultCode resultCode,
                                          String message) {
        AlgorithmExecutionLog execution = stateService.getRequired(executionId);
        try {
            AlgorithmExecutionArtifact inputArtifact = artifactService.getRequired(execution.getInputArtifactId());
            String storageType = inputArtifact.getStorageType();
            AlgorithmFileReadMode readMode = AlgorithmFileReadMode.valueOf(inputArtifact.getReadMode());
            AlgorithmExecutionArtifact output = artifactService.storePath(executionId, AlgorithmArtifactType.OUTPUT,
                    toPath(execution.getOutputLocalPath()), storageType, readMode,
                    statusFile == null ? null : statusFile.getOutputChecksum());
            AlgorithmExecutionArtifact status = artifactService.storePath(executionId, AlgorithmArtifactType.STATUS,
                    toPath(execution.getStatusLocalPath()), storageType, readMode, null);
            AlgorithmExecutionArtifact runLog = artifactService.storePath(executionId, AlgorithmArtifactType.LOG,
                    toPath(execution.getLogLocalPath()), storageType, readMode, null);
            execution.setOutputArtifactId(output.getArtifactId());
            execution.setStatusArtifactId(status.getArtifactId());
            execution.setLogArtifactId(runLog.getArtifactId());
            execution.setAlgorithmResultCode(resultCode.name());
            execution.setRawStatusCode(statusFile == null ? execution.getRawStatusCode() : statusFile.getStatusCode());
            execution.setProgress(statusFile == null ? execution.getProgress() : statusFile.getProgress());
            execution.setErrorMessage(trimError(message));
            if (!stateService.complete(execution, claimToken)) {
                throw new IllegalStateException("算法执行日志终态更新失败: " + executionId);
            }
        } finally {
            slotMapper.release(executionId, claimToken);
            processRegistry.remove(executionId);
        }
        wakeNext(execution);
        sendCompletionEvent(execution);
    }

    /**
     * 发送算法完成事件，发送失败只记录运行日志，不回滚算法终态。
     *
     * @param execution 已完成的算法执行日志
     */
    private void sendCompletionEvent(AlgorithmExecutionLog execution) {
        AlgorithmCompletionEvent event = new AlgorithmCompletionEvent();
        event.setEventId(IdUtils.fastSimpleUUID());
        event.setExecutionId(execution.getExecutionId());
        event.setAlgorithmCode(execution.getAlgorithmCode());
        event.setBusinessType(execution.getBusinessType());
        event.setBusinessId(execution.getBusinessId());
        event.setAlgorithmResultCode(execution.getAlgorithmResultCode());
        event.setOutputArtifactId(execution.getOutputArtifactId());
        event.setStatusArtifactId(execution.getStatusArtifactId());
        event.setLogArtifactId(execution.getLogArtifactId());
        event.setCallbackCode(execution.getCallbackCode());
        event.setCompletedAt(LocalDateTime.now());
        try {
            completionSenderRegistry.send(parseCompletionModes(execution.getCompletionModes()), event);
        } catch (Exception exception) {
            log.warn("算法完成事件发送存在失败通道，executionId={}", execution.getExecutionId(), exception);
        }
    }

    /**
     * 按本次执行选择的调度方式唤醒同一串行组的下一条任务。
     *
     * @param execution 已完成的算法执行日志
     */
    private void wakeNext(AlgorithmExecutionLog execution) {
        try {
            AlgorithmDispatchMode mode = AlgorithmDispatchMode.valueOf(execution.getDispatchMode());
            dispatchRegistry.getRequired(mode).wake(execution.getLaneKey(), execution.getExecutionId());
        } catch (Exception exception) {
            log.warn("唤醒算法串行组失败，laneKey={}", execution.getLaneKey(), exception);
        }
    }

    /**
     * 将本地路径文本转换为路径对象。
     *
     * @param path 本地路径文本
     * @return 路径对象，路径为空时返回空
     */
    private Path toPath(String path) {
        return path == null || path.isBlank() ? null : Path.of(path);
    }

    /**
     * 解析执行日志保存的完成事件发送方式。
     *
     * @param value 完成事件发送方式文本
     * @return 完成事件发送方式列表
     */
    private List<AlgorithmCompletionMode> parseCompletionModes(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .map(AlgorithmCompletionMode::valueOf)
                .toList();
    }

    /**
     * 截断过长的结果说明。
     *
     * @param message 原始结果说明
     * @return 截断后的结果说明
     */
    private String trimError(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 2000 ? message.substring(0, 2000) : message;
    }
}
