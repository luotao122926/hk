package com.hk.message.channel.sms;

import com.hk.message.channel.strategy.MessageConcreteSender;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 短信供应商客户端扩展接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessageSmsClient extends MessageConcreteSender {
    /**
     * 获取短信通道类型。
     *
     * @return 短信通道类型
     */
    @Override
    default MessageChannelType getChannelType() {
        return MessageChannelType.SMS;
    }

    /**
     * 获取默认短信发送类型。
     *
     * @return 默认短信发送类型
     */
    @Override
    default String getSendType() {
        return "defaultSms";
    }

    /**
     * 发送短信。
     *
     * @param envelope 消息信封
     */
    @Override
    void send(MessageEnvelope envelope);
}
