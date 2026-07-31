package com.hk.message.channel.local;

import com.hk.message.channel.MessageChannelSender;
import com.hk.message.core.enums.MessageChannelType;

/**
 * 本地消息次级发送器扩展接口。
 *
 * @author hk
 * @date 2026-07-29 16:00:00
 */
public interface LocalMessageSender extends MessageChannelSender {

    /**
     * 获取本地消息一级通道类型。
     *
     * @return 本地消息一级通道类型
     */
    @Override
    default MessageChannelType getChannelType() {
        return MessageChannelType.LOCAL;
    }
}
