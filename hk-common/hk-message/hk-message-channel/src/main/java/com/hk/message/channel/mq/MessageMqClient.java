package com.hk.message.channel.mq;

import com.hk.message.core.model.MessageEnvelope;

/**
 * MQ 客户端扩展接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessageMqClient {
    /**
     * 发送消息到 MQ。
     *
     * @param topic 消息主题
     * @param envelope 消息信封
     */
    void send(String topic, MessageEnvelope envelope);
}
