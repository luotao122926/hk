package com.hk.common.message.channel.redis;

import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Redis 消息通道配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
public class RedisMessageChannelConfiguration {
    @Bean("redisMessageChannel")
    @ConditionalOnBean(RedisMessageSender.class)
    public MessageChannel redisMessageChannel(List<RedisMessageSender> senders,
                                              ObjectProvider<IMessageOutboxService> outbox) {
        return new RedisMessageChannel(senders, outbox.getIfAvailable());
    }
}
