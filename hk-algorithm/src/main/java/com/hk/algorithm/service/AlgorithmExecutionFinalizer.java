package com.hk.algorithm.service;

import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmMessageContext;
import com.hk.algorithm.domain.model.AlgorithmStatusFile;
import com.hk.algorithm.mapper.AlgorithmExecutionSlotMapper;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 算法进程终态收口服务，保存交接归档并发送输出处理消息。
 *
 * @author hk
 * @date 2026-07-29 12:35:00
 */
@Slf4j
@Service
public class AlgorithmExecutionFinalizer {

    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;

    /**
     * 算法容量槽数据访问接口。
     */
    private final AlgorithmExecutionSlotMapper slotMapper;

    /**
     * 当前节点算法进程注册表。
     */
    private final AlgorithmProcessRegistry processRegistry;

    /**
     * 算法业务组件注册中心。
     */
    private final AlgorithmBusinessComponentRegistry componentRegistry;

    /**
     * 创建算法进程终态收口服务。
     *
     * @param stateService 算法执行状态服务
     * @param slotMapper 算法容量槽数据访问接口
     * @param processRegistry 当前节点算法进程注册表
     * @param componentRegistry 算法业务组件注册中心
     */
    public AlgorithmExecutionFinalizer(AlgorithmExecutionStateService stateService,
                                       AlgorithmExecutionSlotMapper slotMapper,
                                       AlgorithmProcessRegistry processRegistry,
                                       AlgorithmBusinessComponentRegistry componentRegistry) {
        this.stateService = stateService;
        this.slotMapper = slotMapper;
        this.processRegistry = processRegistry;
        this.componentRegistry = componentRegistry;
    }

    /**
     * 根据算法终态状态文件完成进程收口。
     *
     * @param executionId 执行日志主键
     * @param statusFile 算法状态文件内容
     * @param resultCode 归一化算法结果编码
     */
    public void finalizeFromStatus(Long executionId,
                                   AlgorithmStatusFile statusFile,
                                   AlgorithmResultCode resultCode) {
        finalizeExecution(executionId, statusFile, resultCode, statusFile.getMessage(), false);
    }

    /**
     * 将未产生有效终态状态文件的任务按异常结果收口。
     *
     * @param executionId 执行日志主键
     * @param errorMessage 异常说明
     */
    public void finalizeAbnormal(Long executionId, String errorMessage) {
        finalizeAbnormal(executionId, AlgorithmResultCode.ABNORMAL_END, errorMessage);
    }

    /**
     * 使用指定结果编码收口异常执行任务。
     *
     * @param executionId 执行日志主键
     * @param resultCode 归一化算法结果编码
     * @param errorMessage 异常说明
     */
    public void finalizeAbnormal(Long executionId,
                                 AlgorithmResultCode resultCode,
                                 String errorMessage) {
        finalizeExecution(executionId, null, resultCode, errorMessage, false);
    }

    /**
     * 仅在租约持续过期时抢占并完成异常收口。
     *
     * @param executionId 执行日志主键
     * @param errorMessage 异常说明
     */
    public void finalizeExpired(Long executionId, String errorMessage) {
        boolean terminating = AlgorithmExecutionStatus.TERMINATING.name()
                .equals(stateService.getRequired(executionId).getExecutionStatus());
        finalizeExecution(executionId, null,
                terminating ? AlgorithmResultCode.CANCELLED : AlgorithmResultCode.ABNORMAL_END,
                terminating ? "用户请求终止算法运算" : errorMessage, true);
    }

    /**
     * 抢占收口权、上传交接归档并发布算法完成消息。
     *
     * @param executionId 执行日志主键
     * @param statusFile 算法状态文件内容
     * @param resultCode 归一化算法结果编码
     * @param message 结果说明
     * @param expired 是否要求租约保持过期
     */
    private void finalizeExecution(Long executionId,
                                   AlgorithmStatusFile statusFile,
                                   AlgorithmResultCode resultCode,
                                   String message,
                                   boolean expired) {
        boolean terminating = AlgorithmExecutionStatus.TERMINATING.name()
                .equals(stateService.getRequired(executionId).getExecutionStatus());
        if (!(expired ? stateService.beginFinalizingExpired(executionId)
                : stateService.beginFinalizing(executionId))) {
            return;
        }
        if (terminating) {
            resultCode = AlgorithmResultCode.CANCELLED;
            message = "用户请求终止算法运算";
        }
        AlgorithmExecutionLog execution = stateService.getRequired(executionId);
        if (statusFile != null) {
            execution.setProgress(statusFile.getProgress());
        }
        execution.setErrorMessage(trim(message));
        try {
            componentRegistry.getRequired(execution).fileHandler().upload(
                    AlgorithmFileContext.builder()
                            .execution(execution)
                            .scene(AlgorithmFileScene.HANDOFF)
                            .resultCode(resultCode.name())
                            .build());
            if (!stateService.markResultPending(execution)) {
                throw new IllegalStateException("算法执行日志结果待处理状态更新失败: " + executionId);
            }
            sendCompleted(stateService.getRequired(executionId), resultCode);
        } catch (Exception exception) {
            stateService.completeFinalizingFailure(executionId,
                    trim("算法执行交接归档失败: " + exception.getMessage()));
            log.error("算法执行收口失败，executionId={}", executionId, exception);
        } finally {
            slotMapper.release(executionId, execution.getWorkerId());
            processRegistry.remove(executionId);
            wakeup(stateService.getRequired(executionId));
        }
    }

    /**
     * 发送算法进程完成消息，交由输出消费链处理业务数据。
     *
     * @param execution 算法执行日志
     * @param resultCode 算法结果编码
     */
    private void sendCompleted(AlgorithmExecutionLog execution, AlgorithmResultCode resultCode) {
        AlgorithmMessage message = new AlgorithmMessage();
        message.setExecutionId(execution.getExecutionId());
        message.setScene(AlgorithmMessageScene.COMPLETED);
        message.setResultCode(resultCode.name());
        componentRegistry.getRequired(execution).messageHandler().send(
                AlgorithmMessageContext.builder().execution(execution).message(message).build());
    }

    /**
     * 唤醒同一业务类型中的下一条等待任务。
     *
     * @param execution 算法执行日志
     */
    private void wakeup(AlgorithmExecutionLog execution) {
        try {
            componentRegistry.getRequired(execution).messageHandler().wakeup(
                    AlgorithmMessageContext.builder().execution(execution).build());
        } catch (Exception exception) {
            log.warn("唤醒算法等待任务失败，executionId={}", execution.getExecutionId(), exception);
        }
    }

    /**
     * 截断执行日志允许记录的结果说明。
     *
     * @param message 原始说明
     * @return 截断后的说明
     */
    private String trim(String message) {
        return message == null || message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
