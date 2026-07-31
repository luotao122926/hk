package com.hk.message.channel.mq;

import com.hk.message.channel.MessageChannelSender;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;

import static com.hk.message.channel.constant.MessageChannelConstants.DEFAULT_MQ_SEND_TYPE;

/**
 * MQ 客户端扩展接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessageMqClient extends MessageChannelSender {
    /**
     * 获取 MQ 通道类型。
     *
     * @return MQ 通道类型
     */
    @Override
    default MessageChannelType getChannelType() {
        return MessageChannelType.MQ;
    }

    /**
     * 获取默认 MQ 发送类型。
     *
     * @return 默认 MQ 发送类型
     */
    @Override
    default String getSendType() {
        return DEFAULT_MQ_SEND_TYPE;
    }

    /**
     * 发送消息到 MQ。
     *
     * @param envelope 消息信封
     */
    @Override
    void send(MessageEnvelope envelope);
}
