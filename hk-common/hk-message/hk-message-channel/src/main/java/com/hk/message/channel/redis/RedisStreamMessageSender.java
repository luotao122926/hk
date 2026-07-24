package com.hk.message.channel.redis;

import com.hk.common.core.utils.StringUtils;
import com.hk.message.channel.strategy.MessageConcreteSender;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Redis Streams 具体消息发送器。
 *
 * @author hk
 * @date 2026-07-24 22:00:00
 */
@Component
@ConditionalOnBean(StringRedisTemplate.class)
@ConditionalOnMissingBean(RedisStreamMessageSender.class)
public class RedisStreamMessageSender implements MessageConcreteSender {
    /**
     * Redis 字符串模板。
     */
    private final StringRedisTemplate redisTemplate;

    /**
     * 创建 Redis Streams 具体消息发送器。
     *
     * @param redisTemplate Redis 字符串模板
     */
    public RedisStreamMessageSender(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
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
     * 获取 Redis Streams 发送类型。
     *
     * @return Redis Streams 发送类型
     */
    @Override
    public String getSendType() {
        return "redisStream";
    }

    /**
     * 发送消息到 Redis Streams。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        String stream = StringUtils.isEmpty(envelope.getTopic())
                ? "hk:message:stream"
                : envelope.getTopic();
        redisTemplate.opsForStream().add(stream, Map.of(
                "messageId", envelope.getMessageId(),
                "businessType", envelope.getBusinessType(),
                "payload", envelope.getPayloadJson(),
                "traceId", envelope.getTraceId() == null ? "" : envelope.getTraceId()
        ));
    }
}
