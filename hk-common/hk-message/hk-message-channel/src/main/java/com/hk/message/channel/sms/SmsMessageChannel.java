package com.hk.message.channel.sms;

import com.hk.message.channel.retry.AbstractRetryingMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 短信消息通道。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public class SmsMessageChannel extends AbstractRetryingMessageChannel {
    /**
     * 短信客户端。
     */
    private final MessageSmsClient client;

    /**
     * 创建短信通道。
     *
     * @param client 短信客户端
     */
    public SmsMessageChannel(MessageSmsClient client, MessageOutboxGateway outboxGateway) {
        super(outboxGateway);
        this.client = client;
    }

    /**
     * 获取通道类型。
     *
     * @return 短信类型
     */
    @Override
    public MessageChannelType getType() {
        return MessageChannelType.SMS;
    }

    /**
     * 执行一次短信发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    @Override
    protected void doSend(MessageEnvelope envelope) {
        for (String receiver : envelope.getReceivers()) {
            client.send(receiver, envelope.getTitle(), envelope.getContent());
        }
    }

    /**
     * 计算短信通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(20000L, 3000L * Math.max(1, retryCount));
    }
}
