package com.hk.algorithm.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmStatusFile;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.algorithm.service.AlgorithmExecutionStateService;
import com.hk.algorithm.support.AlgorithmProcessRegistry;
import com.hk.algorithm.support.AlgorithmExecutionPathResolver;
import com.hk.algorithm.support.AlgorithmWorkerIdentity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 算法状态文件监控与过期租约回收任务。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Slf4j
@Component
public class AlgorithmStatusMonitorScheduler {
    /**
     * JSON 反序列化器。
     */
    private final ObjectMapper objectMapper;
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;
    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;
    /**
     * 算法执行统一协调器。
     */
    private final AlgorithmExecutionCoordinator executionCoordinator;
    /**
     * 当前节点算法进程注册表。
     */
    private final AlgorithmProcessRegistry processRegistry;
    /**
     * 当前执行节点标识提供器。
     */
    private final AlgorithmWorkerIdentity workerIdentity;
    /**
     * 算法执行日志数据访问接口。
     */
    private final AlgorithmExecutionLogMapper executionMapper;
    /**
     * 算法执行工作文件路径解析器。
     */
    private final AlgorithmExecutionPathResolver pathResolver;

    /**
     * 创建算法状态文件监控任务。
     *
     * @param objectMapper JSON 反序列化器
     * @param properties 算法执行配置
     * @param stateService 算法执行状态服务
     * @param executionCoordinator 算法执行统一协调器
     * @param processRegistry 当前节点算法进程注册表
     * @param workerIdentity 当前执行节点标识提供器
     * @param executionMapper 算法执行日志数据访问接口
     * @param pathResolver 算法执行工作文件路径解析器
     */
    public AlgorithmStatusMonitorScheduler(ObjectMapper objectMapper,
                                           AlgorithmExecutionProperties properties,
                                           AlgorithmExecutionStateService stateService,
                                           AlgorithmExecutionCoordinator executionCoordinator,
                                           AlgorithmProcessRegistry processRegistry,
                                           AlgorithmWorkerIdentity workerIdentity,
                                           AlgorithmExecutionLogMapper executionMapper,
                                           AlgorithmExecutionPathResolver pathResolver) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.stateService = stateService;
        this.executionCoordinator = executionCoordinator;
        this.processRegistry = processRegistry;
        this.workerIdentity = workerIdentity;
        this.executionMapper = executionMapper;
        this.pathResolver = pathResolver;
    }

    /**
     * 读取当前节点运行任务的状态文件并刷新执行租约。
     */
    @Scheduled(fixedDelayString = "${hk.algorithm.monitor-interval-millis:3000}")
    public void monitorStatusFiles() {
        List<AlgorithmExecutionLog> executions = stateService.selectMonitored(workerIdentity.getWorkerId());
        for (AlgorithmExecutionLog execution : executions) {
            try {
                monitor(execution);
            } catch (Exception exception) {
                log.warn("监控算法状态文件失败，executionId={}", execution.getExecutionId(), exception);
            }
        }
        recoverExpiredExecutions();
    }

    /**
     * 监控单个算法执行任务。
     *
     * @param execution 算法执行日志
     * @throws Exception 状态文件读取失败时抛出
     */
    private void monitor(AlgorithmExecutionLog execution) throws Exception {
        if (AlgorithmExecutionStatus.TERMINATING.name().equals(execution.getExecutionStatus())) {
            processRegistry.terminate(execution.getExecutionId());
            executionCoordinator.completeAbnormal(execution.getExecutionId(),
                    AlgorithmResultCode.CANCELLED, "用户请求终止算法运算");
            return;
        }
        String algorithmCode = properties.getRequiredBusinessPolicy(execution.getBusinessType()).getAlgorithmCode();
        AlgorithmExecutionProperties.Definition definition =
                properties.getRequiredDefinition(algorithmCode);
        Path statusPath = pathResolver.resolveStatusPath(execution.getExecutionId());
        if (Files.isRegularFile(statusPath)) {
            AlgorithmStatusFile statusFile;
            try {
                statusFile = objectMapper.readValue(statusPath.toFile(), AlgorithmStatusFile.class);
            } catch (Exception exception) {
                stateService.heartbeat(execution.getExecutionId(), execution.getWorkerId());
                return;
            }
            validateStatus(execution, statusFile);
            stateService.observeStatus(
                    execution.getExecutionId(), execution.getWorkerId(), statusFile.getProgress());
            if (definition.getTerminalStatusCodes().contains(statusFile.getStatusCode())) {
                executionCoordinator.completeFromStatus(execution.getExecutionId(), statusFile,
                        resolveResultCode(definition, statusFile.getStatusCode()));
                return;
            }
        }
        stateService.heartbeat(execution.getExecutionId(), execution.getWorkerId());
        if (isTimedOut(execution)) {
            processRegistry.terminate(execution.getExecutionId());
            executionCoordinator.completeAbnormal(execution.getExecutionId(),
                    AlgorithmResultCode.TIMEOUT, "算法执行超过最大持续时间");
            return;
        }
        processRegistry.find(execution.getExecutionId()).ifPresent(entry -> {
            if (!entry.isAlive() && entry.getExitTime() != null
                    && entry.getExitTime().plusSeconds(properties.getProcessExitGraceSeconds())
                    .isBefore(LocalDateTime.now())) {
                executionCoordinator.completeAbnormal(execution.getExecutionId(),
                        AlgorithmResultCode.ABNORMAL_END,
                        "算法进程已退出但未产生有效终态状态文件，exitCode=" + entry.getExitCode());
            }
        });
    }

    /**
     * 校验状态文件是否属于当前执行任务。
     *
     * @param execution 算法执行日志
     * @param statusFile 算法状态文件内容
     */
    private void validateStatus(AlgorithmExecutionLog execution, AlgorithmStatusFile statusFile) {
        if (!Objects.equals(execution.getExecutionId(), statusFile.getExecutionId())) {
            throw new IllegalArgumentException("算法状态文件的执行标识不匹配");
        }
        if (statusFile.getSequence() == null || statusFile.getSequence() < 1L
                || statusFile.getStatusCode() == null || statusFile.getStatusCode().isBlank()) {
            throw new IllegalArgumentException("算法状态文件缺少有效的序号或状态编码");
        }
    }

    /**
     * 判断算法执行是否超过最大持续时间。
     *
     * @param execution 算法执行日志
     * @return 是否已经超时
     */
    private boolean isTimedOut(AlgorithmExecutionLog execution) {
        return execution.getStartTime() != null && execution.getTimeoutSeconds() != null
                && execution.getStartTime().plusSeconds(execution.getTimeoutSeconds()).isBefore(LocalDateTime.now());
    }

    /**
     * 将算法原始终态编码转换为统一结果编码。
     *
     * @param definition 算法定义
     * @param statusCode 算法原始状态编码
     * @return 统一算法结果编码
     */
    private AlgorithmResultCode resolveResultCode(AlgorithmExecutionProperties.Definition definition,
                                                   String statusCode) {
        if (definition.getSuccessStatusCodes().contains(statusCode)) {
            return AlgorithmResultCode.SUCCESS;
        }
        if (AlgorithmResultCode.CANCELLED.name().equals(statusCode)) {
            return AlgorithmResultCode.CANCELLED;
        }
        return AlgorithmResultCode.FAILED;
    }

    /**
     * 扫描节点故障后遗留的过期租约并进行异常收口。
     */
    private void recoverExpiredExecutions() {
        List<AlgorithmExecutionLog> expired = executionMapper.selectExpiredExecutions(properties.getPollingBatchSize());
        for (AlgorithmExecutionLog execution : expired) {
            executionCoordinator.completeExpired(execution.getExecutionId(),
                    "执行节点租约已过期，任务按异常结束收口");
        }
    }
}
