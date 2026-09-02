package com.hk.common.message.channel.mail;

import com.hk.common.message.channel.MessageChannelSender;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;

import static com.hk.common.message.channel.constant.MessageChannelConstants.DEFAULT_MAIL_SEND_TYPE;

/**
 * 邮件发送客户端扩展接口。
 *
 * @author hk
 * @date 2026-07-24 20:30:00
 */
public interface MailMessageClient extends MessageChannelSender {
    /**
     * 获取邮件通道类型。
     *
     * @return 邮件通道类型
     */
    @Override
    default MessageChannelType getChannelType() {
        return MessageChannelType.MAIL;
    }

    /**
     * 获取默认邮件发送类型。
     *
     * @return 默认邮件发送类型
     */
    @Override
    default String getSendType() {
        return DEFAULT_MAIL_SEND_TYPE;
    }

    /**
     * 发送邮件消息。
     *
     * @param envelope 消息信封
     */
    @Override
    void send(MessageEnvelope envelope);
}
