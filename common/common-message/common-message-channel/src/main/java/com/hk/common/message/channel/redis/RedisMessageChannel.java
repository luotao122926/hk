package com.hk.common.message.channel.redis;

import com.hk.common.message.channel.support.AbstractProviderMessageChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;

import java.util.List;

/**
 * Redis 一级消息通道，统一处理单次发送以及 Pub/Sub 等次级实现选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class RedisMessageChannel extends AbstractProviderMessageChannel<RedisMessageSender> {

    /**
     * 创建 Redis 一级消息通道。
     *
     * @param senders       Redis 次级发送器列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public RedisMessageChannel(List<RedisMessageSender> senders,
                               IMessageOutboxService outboxGateway) {
        super(MessageChannelType.REDIS, senders, outboxGateway);
    }

}



