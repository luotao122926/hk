package com.hk.message.channel.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_PUB_SUB_SEND_TYPE;

/**
 * Redis 发布订阅消息发送器。
 *
 * @author hk
 * @date 2026-07-28 17:14:50
 */
@Component
@ConditionalOnBean(StringRedisTemplate.class)
@ConditionalOnMissingBean(RedisPubSubMessageSender.class)
public class RedisPubSubMessageSender implements RedisMessageSender {

    /**
     * Redis 字符串模板。
     */
    private final StringRedisTemplate redisTemplate;

    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * Redis 发布订阅消息配置。
     */
    private final RedisPubSubMessageProperties properties;

    /**
     * 创建 Redis 发布订阅消息发送器。
     *
     * @param redisTemplate Redis 字符串模板
     * @param objectMapper JSON 序列化器
     * @param properties Redis 发布订阅消息配置
     */
    public RedisPubSubMessageSender(StringRedisTemplate redisTemplate,
                                    ObjectMapper objectMapper,
                                    RedisPubSubMessageProperties properties) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    /**
     * 获取 Redis 通道类型。
     *
     * @return Redis 通道类型
     */
    @Override
    public MessageChannelType getChannelType() {
        return MessageChannelType.REDIS;
    }

    /**
     * 获取 Redis 发布订阅发送类型。
     *
     * @return Redis 发布订阅发送类型
     */
    @Override
    public String getSendType() {
        return REDIS_PUB_SUB_SEND_TYPE;
    }

    /**
     * 将完整消息信封发布到业务主题对应的 Redis 频道。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        try {
            String channel = properties.resolveChannel(envelope.getTopic());
            String message = objectMapper.writeValueAsString(envelope);
            Long subscriberCount = redisTemplate.convertAndSend(channel, message);
            if (subscriberCount == null || subscriberCount <= 0L) {
                throw new IllegalStateException("Redis 发布频道当前没有在线订阅者: " + channel);
            }
        } catch (IllegalStateException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException("Redis 发布订阅消息发送失败", exception);
        }
    }
}
