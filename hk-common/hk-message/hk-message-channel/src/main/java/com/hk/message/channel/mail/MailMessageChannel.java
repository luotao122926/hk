package com.hk.message.channel.mail;

import com.hk.message.channel.retry.AbstractRetryingMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 电子邮件消息通道。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public class MailMessageChannel extends AbstractRetryingMessageChannel {
    /**
     * 邮件发送客户端。
     */
    private final MailMessageClient client;

    /**
     * 创建邮件通道。
     *
     * @param client 邮件发送客户端
     */
    public MailMessageChannel(MailMessageClient client, MessageOutboxGateway outboxGateway) {
        super(outboxGateway);
        this.client = client;
    }

    /**
     * 获取通道类型。
     *
     * @return 邮件类型
     */
    @Override
    public MessageChannelType getType() {
        return MessageChannelType.MAIL;
    }

    /**
     * 执行一次邮件发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    @Override
    protected void doSend(MessageEnvelope envelope) {
        client.send(envelope);
    }

    /**
     * 计算邮件通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(30000L, 5000L * Math.max(1, retryCount));
    }
}
