package com.hk.message.channel.redis;

import com.hk.common.core.utils.StringUtils;
import com.hk.message.channel.retry.AbstractRetryingMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Map;

/**
 * Redis Streams 消息通道。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public class RedisStreamMessageChannel extends AbstractRetryingMessageChannel {
    /**
     * Redis 字符串模板。
     */
    private final StringRedisTemplate redisTemplate;

    /**
     * 创建 Redis Streams 通道。
     *
     * @param redisTemplate Redis 模板
     */
    public RedisStreamMessageChannel(StringRedisTemplate redisTemplate, MessageOutboxGateway outboxGateway) {
        super(outboxGateway);
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取通道类型。
     *
     * @return Redis 类型
     */
    @Override
    public MessageChannelType getType() {
        return MessageChannelType.REDIS;
    }

    /**
     * 执行一次 Redis Stream 发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    @Override
    protected void doSend(MessageEnvelope envelope) {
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

    /**
     * 计算 Redis 通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(15000L, 2000L * Math.max(1, retryCount));
    }
}
