package com.hk.message.channel.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.gateway.MessageInboundDispatcher;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import java.util.List;

import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_TRUE;
import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_CONSUMER_ENABLED_PROPERTY;
import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_PROPERTY_PREFIX;

/**
 * Redis 发布订阅消息消费自动配置。
 *
 * @author hk
 * @date 2026-07-28 17:14:50
 */
@AutoConfiguration
@AutoConfigureAfter(name = "com.hk.message.spring.MessageAutoConfiguration")
@ConditionalOnBean({RedisConnectionFactory.class, MessageInboundDispatcher.class})
@ConditionalOnProperty(
        prefix = REDIS_PROPERTY_PREFIX,
        name = REDIS_CONSUMER_ENABLED_PROPERTY,
        havingValue = PROPERTY_TRUE
)
@EnableConfigurationProperties(RedisPubSubMessageProperties.class)
public class RedisMessageSubscriberAutoConfiguration {

    /**
     * 创建 Redis 发布订阅消息接收器。
     *
     * @param objectMapper JSON 反序列化器
     * @param inboundDispatcher 消息入站统一分发器
     * @return Redis 发布订阅消息接收器
     */
    @Bean
    @ConditionalOnMissingBean
    public RedisPubSubMessageSubscriber redisPubSubMessageSubscriber(
            ObjectMapper objectMapper,
            MessageInboundDispatcher inboundDispatcher) {
        return new RedisPubSubMessageSubscriber(objectMapper, inboundDispatcher);
    }

    /**
     * 创建并启动 Redis 发布订阅监听容器。
     *
     * @param connectionFactory Redis 连接工厂
     * @param subscriber Redis 发布订阅消息接收器
     * @param properties Redis 发布订阅消息配置
     * @return Redis 发布订阅监听容器
     */
    @Bean("messageRedisListenerContainer")
    @ConditionalOnMissingBean(name = "messageRedisListenerContainer")
    public RedisMessageListenerContainer messageRedisListenerContainer(
            RedisConnectionFactory connectionFactory,
            RedisPubSubMessageSubscriber subscriber,
            RedisPubSubMessageProperties properties) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        List<ChannelTopic> topics = properties.resolveConsumerChannels().stream()
                .map(ChannelTopic::new)
                .toList();
        container.addMessageListener(subscriber, topics);
        return container;
    }
}
