package com.hk.message.channel.mail;

import com.hk.message.channel.support.AbstractProviderMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;

import java.util.List;

import static com.hk.message.channel.constant.MessageChannelConstants.MAIL_RETRY_BASE_DELAY_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.MAIL_RETRY_MAX_DELAY_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.MIN_SEND_RETRY_COUNT;

/**
 * 邮件一级消息通道，统一处理收件人校验、重试和邮件客户端选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class MailMessageChannel extends AbstractProviderMessageChannel<MailMessageClient> {

    /**
     * 创建邮件一级消息通道。
     *
     * @param clients 邮件次级客户端列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public MailMessageChannel(List<MailMessageClient> clients, MessageOutboxGateway outboxGateway) {
        super(MessageChannelType.MAIL, clients, outboxGateway);
    }

    /**
     * 在具体邮件客户端发送前校验邮件公共参数。
     *
     * @param sender 已选择的邮件次级客户端
     * @param envelope 消息信封
     */
    @Override
    protected void beforeProviderSend(MailMessageClient sender, MessageEnvelope envelope) {
        if (envelope.getReceivers() == null || envelope.getReceivers().isEmpty()) {
            throw new IllegalArgumentException("邮件接收人不能为空");
        }
    }

    /**
     * 计算邮件通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(MAIL_RETRY_MAX_DELAY_MILLIS,
                MAIL_RETRY_BASE_DELAY_MILLIS * Math.max(MIN_SEND_RETRY_COUNT, retryCount));
    }
}
