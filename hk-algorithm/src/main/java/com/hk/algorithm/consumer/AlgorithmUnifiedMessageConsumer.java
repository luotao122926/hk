package com.hk.algorithm.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import com.hk.algorithm.domain.model.AlgorithmMessage;
import com.hk.algorithm.domain.model.AlgorithmMessageContext;
import com.hk.algorithm.service.AlgorithmExecutionStateService;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.consumer.MessageConsumer;
import com.hk.message.core.model.MessageConsumeContext;
import com.hk.message.core.model.MessageEnvelope;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 算法生命周期统一消息消费者，以执行日志状态迁移确认业务消费权。
 *
 * @author hk
 * @date 2026-07-29 16:03:31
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
     * JSON 反序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 算法执行状态服务。
     */
    private final AlgorithmExecutionStateService stateService;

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
     * @param objectMapper JSON 反序列化器
     * @param stateService 算法执行状态服务
     * @param componentRegistry 算法业务组件注册中心
     * @param executionCoordinator 算法执行统一协调器
     */
    public AlgorithmUnifiedMessageConsumer(ObjectMapper objectMapper,
                                           AlgorithmExecutionStateService stateService,
                                           AlgorithmBusinessComponentRegistry componentRegistry,
                                           AlgorithmExecutionCoordinator executionCoordinator) {
        this.objectMapper = objectMapper;
        this.stateService = stateService;
        this.componentRegistry = componentRegistry;
        this.executionCoordinator = executionCoordinator;
    }

    /**
     * 消费算法生命周期消息，重复消息在状态抢占失败后直接确认。
     *
     * @param context 消息消费上下文
     * @throws Exception 消息反序列化失败时抛出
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
        AlgorithmExecutionLog execution = stateService.getRequired(message.getExecutionId());
        if (!claim(message)) {
            return;
        }
        execution = stateService.getRequired(message.getExecutionId());
        try {
            componentRegistry.getRequired(execution).messageHandler().consume(
                    AlgorithmMessageContext.builder().execution(execution).message(message).build());
            if (message.getScene() == AlgorithmMessageScene.SUBMITTED) {
                executionCoordinator.dispatchAvailable();
            }
        } catch (Exception exception) {
            recordFailure(message, exception);
            log.error("算法生命周期消息消费失败，executionId={}，scene={}",
                    message.getExecutionId(), message.getScene(), exception);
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
            return stateService.beginAssembly(message.getExecutionId());
        }
        if (message.getScene() == AlgorithmMessageScene.COMPLETED) {
            return stateService.beginResultProcessing(message.getExecutionId());
        }
        return false;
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
            stateService.completeAssemblyFailure(message.getExecutionId(), error);
            return;
        }
        stateService.completeResult(message.getExecutionId(), AlgorithmExecutionStatus.ABNORMAL, error, null);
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
