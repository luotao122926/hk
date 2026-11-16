package com.hk.common.message.channel.redis;

import com.hk.common.message.channel.MessageChannelSender;
import com.hk.common.message.core.enums.MessageChannelType;

/**
 * Redis 一级通道下的次级发送器扩展接口。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public interface RedisMessageSender extends MessageChannelSender {

    /**
     * 获取 Redis 一级消息通道类型。
     *
     * @return Redis 消息通道类型
     */
    @Override
    default MessageChannelType getChannelType() {
        return MessageChannelType.REDIS;
    }
}
