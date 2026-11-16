package com.hk.common.message.core.channel;

import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;

/**
 * 消息通道扩展接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessageChannel {
    /**
     * 获取通道类型。
     *
     * @return 通道类型
     */
    MessageChannelType getType();

    /**
     * 发送消息。
     *
     * @param envelope 消息信封
     */
    void send(MessageEnvelope envelope);
}
