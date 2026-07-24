package com.hk.message.channel.strategy;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 具体消息发送器接口。
 *
 * @author hk
 * @date 2026-07-24 22:00:00
 */
public interface MessageConcreteSender {
    /**
     * 获取发送器所属的通道类型。
     *
     * @return 消息通道类型
     */
    MessageChannelType getChannelType();

    /**
     * 获取具体发送类型。
     *
     * @return 具体发送类型
     */
    String getSendType();

    /**
     * 发送消息。
     *
     * @param envelope 消息信封
     */
    void send(MessageEnvelope envelope);
}
