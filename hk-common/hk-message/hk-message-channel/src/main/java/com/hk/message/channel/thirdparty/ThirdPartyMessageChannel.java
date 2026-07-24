package com.hk.message.channel.thirdparty;

import com.hk.message.channel.retry.AbstractRetryingMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 第三方消息客户端通道适配器。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
public class ThirdPartyMessageChannel extends AbstractRetryingMessageChannel {
    /**
     * 第三方消息客户端。
     */
    private final ThirdPartyMessageClient client;

    /**
     * 创建第三方通道适配器。
     *
     * @param client 第三方消息客户端
     */
    public ThirdPartyMessageChannel(ThirdPartyMessageClient client, MessageOutboxGateway outboxGateway) {
        super(outboxGateway);
        this.client = client;
    }

    /**
     * 获取通道类型。
     *
     * @return 通道类型
     */
    @Override
    public MessageChannelType getType() {
        return MessageChannelType.THIRD_PARTY;
    }

    /**
     * 执行一次第三方消息发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    @Override
    protected void doSend(MessageEnvelope envelope) {
        client.send(envelope);
    }

    /**
     * 计算第三方通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(30000L, 5000L * Math.max(1, retryCount));
    }
}
