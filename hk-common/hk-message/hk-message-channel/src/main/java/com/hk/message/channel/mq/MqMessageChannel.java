package com.hk.message.channel.mq;

import com.hk.message.channel.retry.AbstractRetryingMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;

/**
 * MQ 消息通道。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public class MqMessageChannel extends AbstractRetryingMessageChannel {
    /**
     * MQ 客户端。
     */
    private final MessageMqClient client;

    /**
     * 创建 MQ 通道。
     *
     * @param client MQ 客户端
     */
    public MqMessageChannel(MessageMqClient client, MessageOutboxGateway outboxGateway) {
        super(outboxGateway);
        this.client = client;
    }

    /**
     * 获取通道类型。
     *
     * @return MQ 类型
     */
    @Override
    public MessageChannelType getType() {
        return MessageChannelType.MQ;
    }

    /**
     * 执行一次 MQ 发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    @Override
    protected void doSend(MessageEnvelope envelope) {
        client.send(envelope.getTopic(), envelope);
    }

    /**
     * 计算 MQ 通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(10000L, 1000L * Math.max(1, retryCount));
    }
}
