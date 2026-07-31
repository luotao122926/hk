package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import com.hk.algorithm.component.AlgorithmBusinessComponents;
import com.hk.algorithm.component.AlgorithmDataHandler;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmMessageContext;
import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import com.hk.algorithm.domain.model.AlgorithmSubmitResult;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 算法执行公共应用服务，统一处理多业务类型的提交和终止流程。
 *
 * @author hk
 * @date 2026-07-29 20:10:00
 */
@Service
public class AlgorithmExecutionApplicationService {

    /**
     * 算法业务组件注册中心。
     */
    private final AlgorithmBusinessComponentRegistry componentRegistry;

    /**
     * JSON数据转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 业务请求参数校验器。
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
     * 算法执行统一协调器。
     */
    private final AlgorithmExecutionCoordinator executionCoordinator;

    /**
     * 创建算法执行公共应用服务。
     *
     * @param componentRegistry 算法业务组件注册中心
     * @param objectMapper JSON数据转换器
     * @param validator 业务请求参数校验器
     * @param properties 算法执行配置
     * @param executionMapper 算法执行日志数据访问接口
     * @param stateService 算法执行状态服务
     * @param executionCoordinator 算法执行统一协调器
     */
    public AlgorithmExecutionApplicationService(AlgorithmBusinessComponentRegistry componentRegistry,
                                                ObjectMapper objectMapper,
                                                Validator validator,
                                                AlgorithmExecutionProperties properties,
                                                AlgorithmExecutionLogMapper executionMapper,
                                                AlgorithmExecutionStateService stateService,
                                                AlgorithmExecutionCoordinator executionCoordinator) {
        this.componentRegistry = componentRegistry;
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.properties = properties;
        this.executionMapper = executionMapper;
        this.stateService = stateService;
        this.executionCoordinator = executionCoordinator;
    }

    /**
     * 按请求业务类型提交新的算法执行任务。
     *
     * @param request 算法执行提交请求
     * @return 算法提交结果
     */
    public AlgorithmSubmitResult submit(AlgorithmSubmitRequest<JsonNode> request) {
        AlgorithmBusinessComponents components = componentRegistry.getRequired(request.getBusinessType());
        JsonNode payload = bindAndValidate(request.getBusinessData(), components.dataHandler());
        AlgorithmExecutionProperties.BusinessPolicy policy =
                properties.getRequiredBusinessPolicy(request.getBusinessType().getCode());
        AlgorithmExecutionProperties.Definition definition =
                properties.getRequiredDefinition(policy.getAlgorithmCode());
        AlgorithmExecutionLog execution = createExecution(request, policy, definition);
        AlgorithmMessage message = new AlgorithmMessage();
        message.setExecutionId(execution.getExecutionId());
        message.setScene(AlgorithmMessageScene.SUBMITTED);
        message.setPayload(payload);
        try {
            components.messageHandler().send(AlgorithmMessageContext.builder()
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
     * 终止尚未完成的算法执行任务。
     *
     * @param executionId 执行日志主键
     * @return 是否成功修改执行状态
     */
    public boolean terminate(Long executionId) {
        return executionCoordinator.terminate(executionId);
    }

    /**
     * 创建当前业务类型的新执行日志。
     *
     * @param request 算法执行提交请求
     * @param policy 业务类型执行策略
     * @param definition 算法运行定义
     * @return 已保存的算法执行日志
     */
    private AlgorithmExecutionLog createExecution(
            AlgorithmSubmitRequest<JsonNode> request,
            AlgorithmExecutionProperties.BusinessPolicy policy,
            AlgorithmExecutionProperties.Definition definition) {
        AlgorithmExecutionLog execution = new AlgorithmExecutionLog();
        execution.setExecutionId(IdWorker.getId());
        execution.setAlgorithmCode(policy.getAlgorithmCode());
        execution.setBusinessType(request.getBusinessType().getCode());
        execution.setExecutionStatus(AlgorithmExecutionStatus.CREATED.name());
        execution.setTimeoutSeconds(definition.getTimeoutSeconds());
        execution.setVersion(0);
        execution.setProgress(0);
        executionMapper.insert(execution);
        return execution;
    }

    /**
     * 按业务数据处理器声明的类型绑定并校验请求数据。
     *
     * @param businessData 原始业务请求数据
     * @param dataHandler 当前业务数据处理器
     * @param <P> 业务请求数据类型
     * @return 重新序列化后的已校验请求数据
     */
    private <P> JsonNode bindAndValidate(JsonNode businessData,
                                         AlgorithmDataHandler<P> dataHandler) {
        if (businessData == null || businessData.isNull()) {
            throw new ServiceException("算法业务数据不能为空");
        }
        try {
            P request = objectMapper.convertValue(businessData, dataHandler.getRequestType());
            Set<ConstraintViolation<P>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                String message = violations.stream()
                        .map(item -> item.getPropertyPath() + " " + item.getMessage())
                        .sorted()
                        .collect(Collectors.joining("; "));
                throw new ServiceException("算法业务数据校验失败: " + message);
            }
            return objectMapper.valueToTree(request);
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
