package com.hk.common.message.core.channel;

import com.hk.common.message.core.model.MessageEnvelope;

/**
 * 消息一级通道模板，统一执行消息校验并将差异发送行为交给具体通道。
 *
 * @author hk
 * @date 2026-07-29 11:10:00
 */
public abstract class AbstractMessageChannel implements MessageChannel {

    /**
     * 按标准模板校验并发送消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public final void send(MessageEnvelope envelope) {
        validate(envelope);
        beforeSend(envelope);
        doSend(envelope);
    }

    /**
     * 执行当前一级通道的差异发送行为。
     *
     * @param envelope 已通过公共校验的消息信封
     */
    protected abstract void doSend(MessageEnvelope envelope);

    /**
     * 在差异发送行为前执行当前通道的可选扩展逻辑。
     *
     * @param envelope 已通过公共校验的消息信封
     */
    protected void beforeSend(MessageEnvelope envelope) {
    }

    /**
     * 校验消息公共字段及消息声明的通道类型。
     *
     * @param envelope 待校验消息信封
     */
    protected void validate(MessageEnvelope envelope) {
        if (envelope == null) {
            throw new IllegalArgumentException("消息信封不能为空");
        }
        if (envelope.getMessageId() == null || envelope.getMessageId().isBlank()) {
            throw new IllegalArgumentException("消息唯一标识不能为空");
        }
        if (envelope.getBusinessType() == null || envelope.getBusinessType().isBlank()) {
            throw new IllegalArgumentException("消息业务类型不能为空");
        }
        if (envelope.getChannel() == null) {
            throw new IllegalArgumentException("消息通道类型不能为空");
        }
        if (envelope.getChannel() != getType()) {
            throw new IllegalArgumentException("消息通道类型与处理通道不匹配: " + envelope.getChannel());
        }
    }
}
