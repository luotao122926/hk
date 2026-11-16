package com.hk.common.message.spring.consumer;

import com.hk.common.core.trace.TraceContext;

import com.hk.common.message.core.enums.MessageConsumeClaim;
import com.hk.common.message.core.enums.MessageConsumeMode;
import com.hk.common.message.core.enums.MessageConsumeResult;
import com.hk.common.message.core.gateway.MessageInboundDispatcher;
import com.hk.common.message.core.model.MessageConsumeContext;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.service.IMessageConsumeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 统一处理领取、幂等、状态回写和异常收口的消息消费模板。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public abstract class AbstractMessageConsumeTemplate implements MessageInboundDispatcher {

    /**
     * 消息消费日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractMessageConsumeTemplate.class);

    /**
     * 消息消费者注册中心。
     */
    private final MessageConsumerRegistry consumerRegistry;

    /**
     * 消息消费状态网关。
     */
    private final IMessageConsumeService consumeGateway;

    /**
     * 创建统一消息消费模板。
     *
     * @param consumerRegistry 消息消费者注册中心
     * @param consumeGateway   消息消费状态网关
     */
    protected AbstractMessageConsumeTemplate(MessageConsumerRegistry consumerRegistry,
                                             IMessageConsumeService consumeGateway) {
        this.consumerRegistry = consumerRegistry;
        this.consumeGateway = consumeGateway;
    }

    /**
     * 执行固定的消息消费生命周期。
     *
     * @param envelope 消息信封
     * @return 统一消费结果
     */
    @Override
    public final MessageConsumeResult dispatch(MessageEnvelope envelope) {
        validate(envelope);
        try (TraceContext.Scope ignored = TraceContext.open(TraceContext.resolve(envelope.getTraceId()))) {
            if (resolveConsumeMode(envelope) == MessageConsumeMode.BROADCAST) {
                return dispatchBroadcast(envelope);
            }
            if (!envelope.isConsumeRequired()) {
                markNotRequired(envelope);
                return MessageConsumeResult.NOT_REQUIRED;
            }
            MessageConsumeClaim claim = consumeGateway == null
                    ? MessageConsumeClaim.ACQUIRED : consumeGateway.claim(envelope);
            if (claim == MessageConsumeClaim.NOT_REQUIRED) {
                markNotRequired(envelope);
                return MessageConsumeResult.NOT_REQUIRED;
            }
            if (claim == MessageConsumeClaim.DUPLICATE) {
                return MessageConsumeResult.DUPLICATE;
            }
            List<MessageConsumerRegistration> registrations = consumerRegistry.getMatched(envelope);
            if (registrations.isEmpty()) {
                markFailure(envelope, "未找到匹配的消息消费者");
                return MessageConsumeResult.FAILED;
            }
            int executedCount = 0;
            String failureMessage = null;
            for (MessageConsumerRegistration registration : registrations) {
                if (registration.idempotent() && consumeGateway != null
                        && consumeGateway.consumed(envelope.getMessageId(), registration.consumerCode())) {
                    continue;
                }
                executedCount++;
                try {
                    executeConsumer(registration, MessageConsumeContext.builder()
                            .deliveryId(envelope.getDeliveryId())
                            .envelope(envelope)
                            .consumerCode(registration.consumerCode())
                            .build());
                    record(envelope, registration.consumerCode(), true, null);
                } catch (Exception exception) {
                    failureMessage = trimErrorMessage(exception.getMessage());
                    record(envelope, registration.consumerCode(), false, failureMessage);
                }
            }
            if (failureMessage != null) {
                markFailure(envelope, failureMessage);
                return MessageConsumeResult.FAILED;
            }
            if (executedCount == 0) {
                if (consumeGateway != null) {
                    consumeGateway.markDuplicate(envelope.getDeliveryId());
                }
                return MessageConsumeResult.DUPLICATE;
            }
            if (consumeGateway != null) {
                consumeGateway.markSuccess(envelope.getDeliveryId());
            }
            return MessageConsumeResult.SUCCESS;
        }
    }

    /**
     * 在当前服务实例中直接执行广播消息消费者，不访问集中式消费状态。
     *
     * @param envelope 广播消息信封
     * @return 当前实例的消费结果
     */
    private MessageConsumeResult dispatchBroadcast(MessageEnvelope envelope) {
        if (!envelope.isConsumeRequired()) {
            return MessageConsumeResult.NOT_REQUIRED;
        }
        List<MessageConsumerRegistration> registrations = consumerRegistry.getMatched(envelope);
        if (registrations.isEmpty()) {
            return MessageConsumeResult.FAILED;
        }
        boolean failed = false;
        for (MessageConsumerRegistration registration : registrations) {
            try {
                executeConsumer(registration, MessageConsumeContext.builder()
                        .deliveryId(envelope.getDeliveryId())
                        .envelope(envelope)
                        .consumerCode(registration.consumerCode())
                        .build());
            } catch (Exception exception) {
                failed = true;
                LOGGER.error("广播消息消费者执行失败，messageId={}，consumerCode={}",
                        envelope.getMessageId(), registration.consumerCode(), exception);
            }
        }
        return failed ? MessageConsumeResult.FAILED : MessageConsumeResult.SUCCESS;
    }

    /**
     * 获取消息消费模式，并兼容未携带该字段的历史消息。
     *
     * @param envelope 消息信封
     * @return 实际消费模式
     */
    private MessageConsumeMode resolveConsumeMode(MessageEnvelope envelope) {
        return envelope.getConsumeMode() == null ? MessageConsumeMode.NORMAL : envelope.getConsumeMode();
    }

    /**
     * 调用单个业务消费者，子类可以在不改变状态模板的前提下扩展调用行为。
     *
     * @param registration 消费者注册定义
     * @param context      消费上下文
     * @throws Exception 业务消费失败时抛出
     */
    protected void executeConsumer(MessageConsumerRegistration registration,
                                   MessageConsumeContext context) throws Exception {
        registration.consumer().consume(context);
    }

    /**
     * 校验统一消息消费所需字段。
     *
     * @param envelope 消息信封
     */
    private void validate(MessageEnvelope envelope) {
        if (envelope == null || envelope.getDeliveryId() == null || envelope.getDeliveryId().isBlank()) {
            throw new IllegalArgumentException("消息信封及物理投递标识不能为空");
        }
        if (envelope.getMessageId() == null || envelope.getMessageId().isBlank()) {
            throw new IllegalArgumentException("消息标识不能为空");
        }
    }

    /**
     * 保存单个业务消费者的执行明细。
     *
     * @param envelope     消息信封
     * @param consumerCode 消费者编码
     * @param success      是否成功
     * @param errorMessage 失败原因
     */
    private void record(MessageEnvelope envelope,
                        String consumerCode,
                        boolean success,
                        String errorMessage) {
        if (consumeGateway != null) {
            consumeGateway.record(envelope, consumerCode, success, errorMessage);
        }
    }

    /**
     * 标记当前投递不需要消费。
     *
     * @param envelope 消息信封
     */
    private void markNotRequired(MessageEnvelope envelope) {
        if (consumeGateway != null) {
            consumeGateway.markNotRequired(envelope.getDeliveryId());
        }
    }

    /**
     * 标记当前投递消费失败。
     *
     * @param envelope     消息信封
     * @param errorMessage 失败原因
     */
    private void markFailure(MessageEnvelope envelope, String errorMessage) {
        if (consumeGateway != null) {
            consumeGateway.markFailure(envelope.getDeliveryId(), trimErrorMessage(errorMessage));
        }
    }

    /**
     * 截断消息表允许保存的错误信息。
     *
     * @param errorMessage 原始错误信息
     * @return 截断后的错误信息
     */
    private String trimErrorMessage(String errorMessage) {
        if (errorMessage == null) {
            return "";
        }
        return errorMessage.length() > 2000 ? errorMessage.substring(0, 2000) : errorMessage;
    }
}



