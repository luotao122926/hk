package com.hk.message.channel.thirdparty;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 第三方消息客户端扩展接口。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
public interface ThirdPartyMessageClient {
    /**
     * 获取客户端支持的通道。
     *
     * @return 通道类型
     */
    MessageChannelType getType();

    /**
     * 发送第三方消息。
     *
     * @param envelope 消息信封
     */
    void send(MessageEnvelope envelope);
}
