package com.hk.message.channel.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.beans.factory.ObjectProvider;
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
public class RedisPubSubMessageSender implements RedisMessageSender {

    /**
     * Redis 字符串模板提供器。
     */
    private final ObjectProvider<StringRedisTemplate> redisTemplateProvider;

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
     * @param redisTemplateProvider Redis 字符串模板提供器
     * @param objectMapper JSON 序列化器
     * @param properties Redis 发布订阅消息配置
     */
    public RedisPubSubMessageSender(ObjectProvider<StringRedisTemplate> redisTemplateProvider,
                                    ObjectMapper objectMapper,
                                    RedisPubSubMessageProperties properties) {
        this.redisTemplateProvider = redisTemplateProvider;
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
            StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
            if (redisTemplate == null) {
                throw new IllegalStateException("未配置 Redis 字符串模板，无法发送 Redis 消息");
            }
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
