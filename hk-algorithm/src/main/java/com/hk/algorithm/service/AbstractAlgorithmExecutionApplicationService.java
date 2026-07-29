package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmBusinessApplication;
import com.hk.algorithm.component.AlgorithmMessageHandler;
import com.hk.algorithm.component.AlgorithmProcessHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmMessageContext;
import com.hk.algorithm.domain.model.AlgorithmSubmitResult;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 算法执行应用服务模板，统一实现请求绑定、执行日志创建、提交和终止流程。
 *
 * @param <P> 当前业务类型的提交参数类型
 * @author hk
 * @date 2026-07-29 12:20:00
 */
public abstract class AbstractAlgorithmExecutionApplicationService<P>
        implements AlgorithmBusinessApplication {

    /**
     * 业务请求参数类型。
     */
    private final JavaType requestType;

    /**
     * JSON 数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 请求参数校验器。
     */
    private final Validator validator;

    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * 算法执行日志数据访问接口。
     */
    private final AlgorithmExecutionLogMapper executionMapper;

    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;

    /**
     * 当前业务消息处理器。
     */
    private final AlgorithmMessageHandler messageHandler;

    /**
     * 当前业务进程处理器。
     */
    private final AlgorithmProcessHandler processHandler;

    /**
     * 创建算法执行应用服务模板。
     *
     * @param requestType 业务请求参数类型
     * @param objectMapper JSON 数据转换器
     * @param validator 请求参数校验器
     * @param properties 算法执行配置
     * @param executionMapper 算法执行日志数据访问接口
     * @param stateService 算法执行状态服务
     * @param messageHandler 当前业务消息处理器
     * @param processHandler 当前业务进程处理器
     */
    protected AbstractAlgorithmExecutionApplicationService(JavaType requestType,
                                                           ObjectMapper objectMapper,
                                                           Validator validator,
                                                           AlgorithmExecutionProperties properties,
                                                           AlgorithmExecutionLogMapper executionMapper,
                                                           AlgorithmExecutionStateService stateService,
                                                           AlgorithmMessageHandler messageHandler,
                                                           AlgorithmProcessHandler processHandler) {
        this.requestType = requestType;
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.properties = properties;
        this.executionMapper = executionMapper;
        this.stateService = stateService;
        this.messageHandler = messageHandler;
        this.processHandler = processHandler;
    }

    /**
     * 创建执行日志并发送算法提交消息。
     *
     * @param businessData 业务请求数据
     * @return 算法提交结果
     */
    @Override
    public final AlgorithmSubmitResult submit(JsonNode businessData) {
        P request = bindRequest(businessData);
        AlgorithmExecutionProperties.BusinessPolicy policy =
                properties.getRequiredBusinessPolicy(getBusinessType().getCode());
        AlgorithmExecutionProperties.Definition definition =
                properties.getRequiredDefinition(policy.getAlgorithmCode());
        AlgorithmExecutionLog execution = new AlgorithmExecutionLog();
        execution.setExecutionId(IdWorker.getId());
        execution.setAlgorithmCode(policy.getAlgorithmCode());
        execution.setBusinessType(getBusinessType().getCode());
        execution.setExecutionStatus(AlgorithmExecutionStatus.CREATED.name());
        execution.setTimeoutSeconds(definition.getTimeoutSeconds());
        execution.setVersion(0);
        execution.setProgress(0);
        executionMapper.insert(execution);

        AlgorithmMessage message = new AlgorithmMessage();
        message.setExecutionId(execution.getExecutionId());
        message.setScene(AlgorithmMessageScene.SUBMITTED);
        message.setPayload(objectMapper.valueToTree(request));
        try {
            messageHandler.send(AlgorithmMessageContext.builder()
                    .execution(execution)
                    .message(message)
                    .build());
        } catch (RuntimeException exception) {
            stateService.completeAssemblyFailure(execution.getExecutionId(), trim(exception.getMessage()));
            throw exception;
        }
        return new AlgorithmSubmitResult(execution.getExecutionId(), execution.getExecutionStatus());
    }

    /**
     * 终止尚未结束的算法执行任务。
     *
     * @param executionId 执行日志主键
     * @return 是否成功修改执行状态
     */
    @Override
    public final boolean terminate(Long executionId) {
        AlgorithmExecutionLog execution = stateService.getRequired(executionId);
        AlgorithmExecutionStatus status = AlgorithmExecutionStatus.valueOf(execution.getExecutionStatus());
        if (stateService.isTerminal(status) || status == AlgorithmExecutionStatus.RESULT_PENDING
                || status == AlgorithmExecutionStatus.RESULT_PROCESSING
                || status == AlgorithmExecutionStatus.FINALIZING) {
            return false;
        }
        if (!stateService.requestTermination(executionId)) {
            return false;
        }
        processHandler.terminate(executionId);
        AlgorithmExecutionLog updated = stateService.getRequired(executionId);
        if (AlgorithmExecutionStatus.CANCELLED.name().equals(updated.getExecutionStatus())) {
            messageHandler.wakeup(AlgorithmMessageContext.builder().execution(updated).build());
        }
        return true;
    }

    /**
     * 将 JSON 数据绑定为当前业务声明的请求类型并执行参数校验。
     *
     * @param businessData 外部业务数据
     * @return 完成绑定和校验的业务参数
     */
    private P bindRequest(JsonNode businessData) {
        if (businessData == null || businessData.isNull()) {
            throw new ServiceException("算法业务数据不能为空");
        }
        try {
            P request = objectMapper.convertValue(businessData, requestType);
            Set<ConstraintViolation<P>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                String message = violations.stream()
                        .map(item -> item.getPropertyPath() + " " + item.getMessage())
                        .sorted()
                        .collect(Collectors.joining("; "));
                throw new ServiceException("算法业务数据校验失败: " + message);
            }
            return request;
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("算法业务数据类型转换失败: " + exception.getMessage());
        }
    }

    /**
     * 截断执行日志允许记录的异常说明。
     *
     * @param message 原始异常说明
     * @return 截断后的异常说明
     */
    private String trim(String message) {
        return message == null || message.length() <= 2000 ? message : message.substring(0, 2000);
    }
}
