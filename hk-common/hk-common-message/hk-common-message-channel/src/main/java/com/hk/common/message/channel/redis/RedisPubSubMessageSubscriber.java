package com.hk.common.message.channel.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.common.message.core.gateway.MessageInboundDispatcher;
import com.hk.common.message.core.model.MessageEnvelope;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

import java.nio.charset.StandardCharsets;

/**
 * Redis 发布订阅消息接收器。
 *
 * @author hk
 * @date 2026-07-28 17:14:50
 */
@Slf4j
public class RedisPubSubMessageSubscriber implements MessageListener {

    /**
     * JSON 反序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 消息入站统一分发器。
     */
    private final MessageInboundDispatcher inboundDispatcher;

    /**
     * 创建 Redis 发布订阅消息接收器。
     *
     * @param objectMapper      JSON 反序列化器
     * @param inboundDispatcher 消息入站统一分发器
     */
    public RedisPubSubMessageSubscriber(ObjectMapper objectMapper,
                                        MessageInboundDispatcher inboundDispatcher) {
        this.objectMapper = objectMapper;
        this.inboundDispatcher = inboundDispatcher;
    }

    /**
     * 接收 Redis 频道消息并交给统一业务监听器分发。
     *
     * @param message Redis 原始消息
     * @param pattern 命中的订阅频道模式
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            MessageEnvelope envelope = objectMapper.readValue(message.getBody(), MessageEnvelope.class);
            inboundDispatcher.dispatch(envelope);
        } catch (Exception exception) {
            log.error("Redis 发布订阅消息消费失败，channel={}",
                    new String(message.getChannel(), StandardCharsets.UTF_8), exception);
        }
    }
}
