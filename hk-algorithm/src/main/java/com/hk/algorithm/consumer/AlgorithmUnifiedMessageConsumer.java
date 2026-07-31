package com.hk.algorithm.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import com.hk.algorithm.component.AlgorithmBusinessComponents;
import com.hk.algorithm.component.AlgorithmDataHandler;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.enums.AlgorithmResultCode;
import com.hk.algorithm.domain.model.AlgorithmAssemblyContext;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmMessageContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.algorithm.service.IAlgorithmExecutionService;
import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.consumer.MessageConsumer;
import com.hk.message.core.model.MessageConsumeContext;
import com.hk.message.core.model.MessageEnvelope;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 算法生命周期统一消息消费者，负责公共状态迁移和业务能力编排。
 *
 * @author hk
 * @date 2026-07-29 20:10:00
 */
@Slf4j
@Component
@MessageListener(
        businessType = AlgorithmMessageConstants.BUSINESS_TYPE,
        topic = AlgorithmMessageConstants.TOPIC,
        consumerCode = AlgorithmMessageConstants.CONSUMER
)
public class AlgorithmUnifiedMessageConsumer implements MessageConsumer {

    /**
     * JSON反序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 业务请求参数校验器。
     */
    private final Validator validator;

    /**
     * 算法执行标准服务。
     */
    private final IAlgorithmExecutionService executionService;

    /**
     * 算法业务组件注册中心。
     */
    private final AlgorithmBusinessComponentRegistry componentRegistry;

    /**
     * 算法执行统一协调器。
     */
    private final AlgorithmExecutionCoordinator executionCoordinator;

    /**
     * 创建算法生命周期统一消息消费者。
     *
     * @param objectMapper JSON反序列化器
     * @param validator 业务请求参数校验器
     * @param executionService 算法执行标准服务
     * @param componentRegistry 算法业务组件注册中心
     * @param executionCoordinator 算法执行统一协调器
     */
    public AlgorithmUnifiedMessageConsumer(ObjectMapper objectMapper,
                                           Validator validator,
                                           IAlgorithmExecutionService executionService,
                                           AlgorithmBusinessComponentRegistry componentRegistry,
                                           AlgorithmExecutionCoordinator executionCoordinator) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.executionService = executionService;
        this.componentRegistry = componentRegistry;
        this.executionCoordinator = executionCoordinator;
    }

    /**
     * 消费算法生命周期消息，重复消息在状态抢占失败后直接确认。
     *
     * @param context 消息消费上下文
     * @throws Exception 消息反序列化或业务处理失败时抛出
     */
    @Override
    public void consume(MessageConsumeContext context) throws Exception {
        MessageEnvelope envelope = context.getEnvelope();
        AlgorithmMessage message = objectMapper.readValue(envelope.getPayloadJson(), AlgorithmMessage.class);
        if (message == null || message.getExecutionId() == null || message.getScene() == null) {
            log.warn("忽略缺少执行标识或场景的算法消息，messageId={}", envelope.getMessageId());
            return;
        }
        String expectedId = "algorithm:" + message.getExecutionId() + ":" + message.getScene().name();
        if (!expectedId.equals(envelope.getMessageId())) {
            log.warn("忽略消息标识协议不匹配的算法消息，messageId={}", envelope.getMessageId());
            return;
        }
        AlgorithmExecutionLog execution = executionService.getRequired(message.getExecutionId());
        if (!claim(message)) {
            return;
        }
        execution = executionService.getRequired(message.getExecutionId());
        AlgorithmBusinessComponents components = componentRegistry.getRequired(execution);
        try {
            if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
                consumeSubmitted(execution, message, components);
                executionCoordinator.dispatchAvailable();
                return;
            }
            consumeCompleted(execution, message, components);
        } catch (Exception exception) {
            recordFailure(message, exception);
            log.error("算法生命周期消息消费失败，executionId={}，scene={}",
                    message.getExecutionId(), message.getScene(), exception);
        }
    }

    /**
     * 消费提交消息并在输入归档上传后进入等待执行状态。
     *
     * @param execution 算法执行日志
     * @param message 算法提交消息
     * @param components 当前业务类型的完整能力集合
     * @throws Exception 数据组装、文件上传或状态迁移失败时抛出
     */
    private void consumeSubmitted(AlgorithmExecutionLog execution,
                                  AlgorithmMessage message,
                                  AlgorithmBusinessComponents components) throws Exception {
        AlgorithmFileContext fileContext = AlgorithmFileContext.builder()
                .execution(execution)
                .scene(AlgorithmFileScene.INPUT)
                .build();
        try {
            prepareInput(components.dataHandler(), execution, message);
            components.fileHandler().upload(fileContext);
            if (!executionService.queueAfterAssembly(execution.getExecutionId())) {
                throw new IllegalStateException("算法输入组装状态已变化");
            }
        } finally {
            components.fileHandler().cleanup(fileContext);
        }
    }

    /**
     * 按业务数据类型重新绑定提交消息并生成本地输入文件。
     *
     * @param dataHandler 当前业务数据处理器
     * @param execution 算法执行日志
     * @param message 算法提交消息
     * @param <P> 业务请求数据类型
     * @throws Exception 请求数据校验或输入文件生成失败时抛出
     */
    private <P> void prepareInput(AlgorithmDataHandler<P> dataHandler,
                                  AlgorithmExecutionLog execution,
                                  AlgorithmMessage message) throws Exception {
        P businessData = objectMapper.convertValue(message.getPayload(), dataHandler.getRequestType());
        Set<ConstraintViolation<P>> violations = validator.validate(businessData);
        if (!violations.isEmpty()) {
            String error = violations.stream()
                    .map(item -> item.getPropertyPath() + " " + item.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException("算法业务数据校验失败: " + error);
        }
        dataHandler.prepareInput(new AlgorithmAssemblyContext<>(execution, businessData));
    }

    /**
     * 消费算法完成消息并统一完成输出下载、业务处理、归档和提示。
     *
     * @param execution 算法执行日志
     * @param message 算法完成消息
     * @param components 当前业务类型的完整能力集合
     */
    private void consumeCompleted(AlgorithmExecutionLog execution,
                                  AlgorithmMessage message,
                                  AlgorithmBusinessComponents components) {
        AlgorithmFileContext handoff = AlgorithmFileContext.builder()
                .execution(execution)
                .scene(AlgorithmFileScene.HANDOFF)
                .resultCode(message.getResultCode())
                .build();
        AlgorithmParseResult parseResult;
        AlgorithmExecutionStatus finalStatus;
        try {
            components.fileHandler().download(handoff);
            parseResult = components.dataHandler().processOutput(handoff);
            components.fileHandler().upload(AlgorithmFileContext.builder()
                    .execution(execution)
                    .scene(AlgorithmFileScene.FINAL_ARCHIVE)
                    .resultCode(message.getResultCode())
                    .build());
            finalStatus = parseResult.isSuccess()
                    ? resultStatus(message.getResultCode()) : AlgorithmExecutionStatus.ABNORMAL;
        } catch (Exception exception) {
            parseResult = new AlgorithmParseResult(false, trim(exception.getMessage()));
            finalStatus = AlgorithmExecutionStatus.ABNORMAL;
            log.warn("算法输出处理失败，executionId={}", execution.getExecutionId(), exception);
        }
        cleanup(components, handoff);
        if (!executionService.completeResult(execution.getExecutionId(), finalStatus,
                trim(parseResult.getMessage()), execution.getProgress())) {
            throw new IllegalStateException("算法执行最终状态更新失败: " + execution.getExecutionId());
        }
        AlgorithmMessage notifyMessage = new AlgorithmMessage();
        notifyMessage.setExecutionId(execution.getExecutionId());
        notifyMessage.setScene(AlgorithmMessageScene.NOTIFY);
        notifyMessage.setResultCode(message.getResultCode());
        components.messageHandler().notifyResult(AlgorithmMessageContext.builder()
                .execution(executionService.getRequired(execution.getExecutionId()))
                .message(notifyMessage)
                .parseResult(parseResult)
                .build());
    }

    /**
     * 清理完成业务处理的算法临时文件。
     *
     * @param components 当前业务类型的完整能力集合
     * @param context 算法交接文件上下文
     */
    private void cleanup(AlgorithmBusinessComponents components,
                         AlgorithmFileContext context) {
        try {
            components.fileHandler().cleanup(context);
        } catch (Exception exception) {
            log.warn("算法临时文件清理失败，executionId={}",
                    context.getExecution().getExecutionId(), exception);
        }
    }

    /**
     * 通过执行日志状态迁移获得当前消息的业务消费权。
     *
     * @param message 算法生命周期消息
     * @return 是否获得消费权
     */
    private boolean claim(AlgorithmMessage message) {
        if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
            return executionService.beginAssembly(message.getExecutionId());
        }
        if (message.getScene() == AlgorithmMessageScene.COMPLETED) {
            return executionService.beginResultProcessing(message.getExecutionId());
        }
        return false;
    }

    /**
     * 根据算法结果编码生成最终执行状态。
     *
     * @param resultCode 算法结果编码
     * @return 最终执行状态
     */
    private AlgorithmExecutionStatus resultStatus(String resultCode) {
        if (AlgorithmResultCode.SUCCESS.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.SUCCESS;
        }
        if (AlgorithmResultCode.FAILED.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.FAILED;
        }
        if (AlgorithmResultCode.CANCELLED.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.CANCELLED;
        }
        if (AlgorithmResultCode.TIMEOUT.name().equals(resultCode)) {
            return AlgorithmExecutionStatus.TIMEOUT;
        }
        return AlgorithmExecutionStatus.ABNORMAL;
    }

    /**
     * 将消息消费异常直接记录到执行日志，不触发算法重试。
     *
     * @param message 算法生命周期消息
     * @param exception 消费异常
     */
    private void recordFailure(AlgorithmMessage message, Exception exception) {
        String error = trim(exception.getMessage());
        if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
            executionService.completeAssemblyFailure(message.getExecutionId(), error);
            return;
        }
        executionService.completeResult(message.getExecutionId(), AlgorithmExecutionStatus.ABNORMAL, error, null);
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
