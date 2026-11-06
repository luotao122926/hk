package com.hk.common.message.channel.mq;

import com.hk.common.message.channel.MessageChannelSender;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;

import static com.hk.common.message.channel.constant.MessageChannelConstants.DEFAULT_MQ_SEND_TYPE;
import static com.hk.common.message.core.constant.MessageCoreConstants.DEFAULT_MQ_GROUP;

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
     * 解析 MQ 消息分组，未指定时使用默认分组。
     *
     * @param envelope 消息信封
     * @return MQ 消息分组
     */
    default String resolveGroup(MessageEnvelope envelope) {
        if (envelope == null || envelope.getGroup() == null || envelope.getGroup().isBlank()) {
            return DEFAULT_MQ_GROUP;
        }
        return envelope.getGroup().trim();
    }

    /**
     * 将解析后的 MQ 分组写入待发送消息信封。
     *
     * @param envelope 原始消息信封
     * @return 已标准化分组的消息信封
     */
    default MessageEnvelope normalizeGroup(MessageEnvelope envelope) {
        String group = resolveGroup(envelope);
        if (envelope != null && group.equals(envelope.getGroup())) {
            return envelope;
        }
        if (envelope == null) {
            throw new IllegalArgumentException("MQ 消息信封不能为空");
        }
        return envelope.toBuilder().group(group).build();
    }

    /**
     * 发送消息到 MQ。
     *
     * @param envelope 消息信封
     */
    @Override
    void send(MessageEnvelope envelope);
}
