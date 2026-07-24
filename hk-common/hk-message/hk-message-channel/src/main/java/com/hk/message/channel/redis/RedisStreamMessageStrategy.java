package com.hk.message.channel.redis;

import com.hk.message.channel.strategy.AbstractMessageClientStrategy;
import com.hk.message.channel.strategy.MessageConcreteSender;
import com.hk.message.core.enums.MessageChannelType;

import java.util.List;

/**
 * Redis 通道消息策略。
 *
 * @author hk
 * @date 2026-07-24 22:00:00
 */
public class RedisStreamMessageStrategy extends AbstractMessageClientStrategy {
    /**
     * 创建 Redis 通道消息策略。
     *
     * @param senderList 具体发送器列表
     */
    public RedisStreamMessageStrategy(List<MessageConcreteSender> senderList) {
        super(MessageChannelType.REDIS, senderList, 2000L, 15000L);
    }
}
