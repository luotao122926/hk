package com.hk.common.message.channel.thirdparty;

import com.hk.common.message.channel.MessageChannelSender;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;

/**
 * 第三方消息客户端扩展接口。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
public interface ThirdPartyMessageClient extends MessageChannelSender {
    /**
     * 获取第三方通道类型。
     *
     * @return 第三方通道类型
     */
    @Override
    default MessageChannelType getChannelType() {
        return MessageChannelType.THIRD_PARTY;
    }

    /**
     * 发送第三方消息。
     *
     * @param envelope 消息信封
     */
    @Override
    void send(MessageEnvelope envelope);
}
