package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.dispatch.AlgorithmDispatchStrategyRegistry;
import com.hk.algorithm.domain.AlgorithmExecutionArtifact;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmArtifactStoreStatus;
import com.hk.algorithm.domain.enums.AlgorithmArtifactType;
import com.hk.algorithm.domain.enums.AlgorithmCompletionMode;
import com.hk.algorithm.domain.enums.AlgorithmDispatchMode;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmFileReadMode;
import com.hk.algorithm.domain.enums.AlgorithmInvocationMode;
import com.hk.algorithm.domain.enums.AlgorithmMessagePromptType;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import com.hk.algorithm.domain.model.AlgorithmSubmitResult;
import com.hk.algorithm.extension.AlgorithmDataAssembler;
import com.hk.algorithm.extension.AlgorithmDataAssemblerRegistry;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 算法执行应用服务，负责提交、数据组装、输入上传和调度触发。
 *
 * @author hk
 * @date 2026-07-27 20:00:00
 */
@Service
public class AlgorithmExecutionApplicationService {
    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;
    /**
     * 算法执行日志数据访问接口。
     */
    private final AlgorithmExecutionLogMapper executionMapper;
    /**
     * 算法输入数据组装器注册中心。
     */
    private final AlgorithmDataAssemblerRegistry assemblerRegistry;
    /**
     * 算法文件制品服务。
     */
    private final AlgorithmArtifactService artifactService;
    /**
     * 算法调度策略注册中心。
     */
    private final AlgorithmDispatchStrategyRegistry dispatchRegistry;
    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;

    /**
     * 创建算法执行应用服务。
     *
     * @param objectMapper JSON 序列化器
     * @param properties 算法执行配置
     * @param executionMapper 算法执行日志数据访问接口
     * @param assemblerRegistry 算法输入数据组装器注册中心
     * @param artifactService 算法文件制品服务
     * @param dispatchRegistry 算法调度策略注册中心
     * @param stateService 算法执行状态服务
     */
    public AlgorithmExecutionApplicationService(ObjectMapper objectMapper,
                                                AlgorithmExecutionProperties properties,
                                                AlgorithmExecutionLogMapper executionMapper,
                                                AlgorithmDataAssemblerRegistry assemblerRegistry,
                                                AlgorithmArtifactService artifactService,
                                                AlgorithmDispatchStrategyRegistry dispatchRegistry,
                                                AlgorithmExecutionStateService stateService) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.executionMapper = executionMapper;
        this.assemblerRegistry = assemblerRegistry;
        this.artifactService = artifactService;
        this.dispatchRegistry = dispatchRegistry;
        this.stateService = stateService;
    }

    /**
     * 提交算法执行请求；相同请求标识会直接返回已有执行记录。
     *
     * @param request 算法执行提交请求
     * @return 算法执行提交结果
     */
    public AlgorithmSubmitResult submit(AlgorithmSubmitRequest request) {
        AlgorithmExecutionLog existing = stateService.findByRequestId(request.getRequestId());
        if (existing != null) {
            return new AlgorithmSubmitResult(existing.getExecutionId(), existing.getExecutionStatus());
        }
        AlgorithmDispatchMode dispatchMode = parseDispatchMode(request.getDispatchMode());
        AlgorithmFileReadMode readMode = parseReadMode(request.getReadMode());
        List<AlgorithmCompletionMode> completionModes = parseCompletionModes(request.getCompletionModes());
        AlgorithmExecutionProperties.Definition definition =
                properties.getRequiredDefinition(request.getAlgorithmCode());
        AlgorithmExecutionLog execution = createExecution(request, dispatchMode, completionModes, definition);
        execution.setExecutionId(IdWorker.getId());
        execution.setQueueSeq(execution.getExecutionId());
        try {
            executionMapper.insert(execution);
        } catch (DuplicateKeyException exception) {
            AlgorithmExecutionLog concurrent = stateService.findByRequestId(request.getRequestId());
            if (concurrent != null) {
                return new AlgorithmSubmitResult(concurrent.getExecutionId(), concurrent.getExecutionStatus());
            }
            throw exception;
        }
        try {
            Path inputPath = properties.getWorkRoot().resolve("assembly")
                    .resolve(execution.getExecutionId() + "-input.json").toAbsolutePath().normalize();
            Files.createDirectories(inputPath.getParent());
            AlgorithmDataAssembler assembler = assemblerRegistry.getRequired(
                    request.getAlgorithmCode(), request.getBusinessType());
            objectMapper.writeValue(inputPath.toFile(), assembler.assemble(request));
            String storageType = isBlank(request.getStorageType()) ? properties.getStorageType() : request.getStorageType();
            AlgorithmExecutionArtifact inputArtifact = artifactService.storePath(execution.getExecutionId(),
                    AlgorithmArtifactType.INPUT, inputPath, storageType, readMode, null);
            if (!AlgorithmArtifactStoreStatus.STORED.name().equals(inputArtifact.getStoreStatus())) {
                throw new ServiceException("算法输入文件保存失败: " + inputArtifact.getErrorMessage());
            }
            execution.setInputArtifactId(inputArtifact.getArtifactId());
            execution.setExecutionStatus(AlgorithmExecutionStatus.QUEUED.name());
            if (executionMapper.updateById(execution) != 1) {
                throw new ServiceException("算法执行日志进入等待状态失败");
            }
            dispatchAfterCommit(dispatchMode, execution);
            return new AlgorithmSubmitResult(execution.getExecutionId(), execution.getExecutionStatus());
        } catch (Exception exception) {
            markAssemblyFailed(execution, exception);
            throw exception instanceof ServiceException serviceException
                    ? serviceException : new ServiceException("算法输入数据组装失败: " + exception.getMessage());
        }
    }

    /**
     * 创建处于数据组装阶段的执行日志。
     *
     * @param request 算法执行提交请求
     * @param dispatchMode 调度方式
     * @param completionModes 完成事件发送方式列表
     * @param definition 算法定义
     * @return 算法执行日志
     */
    private AlgorithmExecutionLog createExecution(AlgorithmSubmitRequest request,
                                                   AlgorithmDispatchMode dispatchMode,
                                                   List<AlgorithmCompletionMode> completionModes,
                                                   AlgorithmExecutionProperties.Definition definition) {
        AlgorithmExecutionLog execution = new AlgorithmExecutionLog();
        execution.setRequestId(request.getRequestId());
        execution.setAlgorithmCode(request.getAlgorithmCode());
        execution.setAlgorithmVersion(request.getAlgorithmVersion());
        execution.setBusinessType(request.getBusinessType());
        execution.setBusinessId(request.getBusinessId());
        execution.setLaneKey(request.getLaneKey());
        execution.setExecutionStatus(AlgorithmExecutionStatus.ASSEMBLING.name());
        execution.setInvocationMode(isBlank(request.getInvocationMode())
                ? AlgorithmInvocationMode.LOCAL.name() : AlgorithmInvocationMode.valueOf(request.getInvocationMode()).name());
        execution.setDispatchMode(dispatchMode.name());
        execution.setCompletionModes(completionModes.stream().map(Enum::name).collect(Collectors.joining(",")));
        execution.setCallbackCode(request.getCallbackCode());
        execution.setNotifyEnabled(request.getNotifyEnabled() == null
                ? properties.isNotifyEnabled() : request.getNotifyEnabled());
        execution.setMessagePromptType(isBlank(request.getMessagePromptType())
                ? properties.getMessagePromptType().name()
                : AlgorithmMessagePromptType.valueOf(request.getMessagePromptType()).name());
        execution.setTimeoutSeconds(definition.getTimeoutSeconds());
        execution.setVersion(0);
        execution.setProgress(0);
        return execution;
    }

    /**
     * 在数据库事务提交后触发所选调度策略。
     *
     * @param dispatchMode 调度方式
     * @param execution 算法执行日志
     */
    private void dispatchAfterCommit(AlgorithmDispatchMode dispatchMode, AlgorithmExecutionLog execution) {
        Runnable dispatch = () -> dispatchRegistry.getRequired(dispatchMode).dispatch(execution);
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            dispatch.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            /**
             * 数据库事务提交完成后触发算法调度。
             */
            @Override
            public void afterCommit() {
                dispatch.run();
            }
        });
    }

    /**
     * 将输入组装失败的执行记录收口为已完成异常结果。
     *
     * @param execution 算法执行日志
     * @param exception 输入组装异常
     */
    private void markAssemblyFailed(AlgorithmExecutionLog execution, Exception exception) {
        executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, execution.getExecutionId())
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ASSEMBLING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.COMPLETED.name())
                .set(AlgorithmExecutionLog::getAlgorithmResultCode, AlgorithmResultCode.ABNORMAL_END.name())
                .set(AlgorithmExecutionLog::getErrorMessage, trimError(exception.getMessage()))
                .setSql("complete_time = now(), update_time = now(), version = version + 1"));
    }

    /**
     * 解析调度方式，未指定时使用默认配置。
     *
     * @param value 调度方式文本
     * @return 调度方式
     */
    private AlgorithmDispatchMode parseDispatchMode(String value) {
        return isBlank(value) ? properties.getDispatchMode() : AlgorithmDispatchMode.valueOf(value);
    }

    /**
     * 解析文件读取方式，未指定时使用默认配置。
     *
     * @param value 文件读取方式文本
     * @return 文件读取方式
     */
    private AlgorithmFileReadMode parseReadMode(String value) {
        return isBlank(value) ? properties.getReadMode() : AlgorithmFileReadMode.valueOf(value);
    }

    /**
     * 解析完成事件发送方式列表，未指定时使用默认配置。
     *
     * @param value 完成事件发送方式文本
     * @return 完成事件发送方式列表
     */
    private List<AlgorithmCompletionMode> parseCompletionModes(String value) {
        if (isBlank(value)) {
            return properties.getCompletionModes();
        }
        return List.of(value.split(",")).stream()
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .map(AlgorithmCompletionMode::valueOf)
                .toList();
    }

    /**
     * 判断文本是否为空。
     *
     * @param value 待判断文本
     * @return 文本是否为空
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 截断过长异常信息。
     *
     * @param message 原始异常信息
     * @return 截断后的异常信息
     */
    private String trimError(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 2000 ? message.substring(0, 2000) : message;
    }
}
