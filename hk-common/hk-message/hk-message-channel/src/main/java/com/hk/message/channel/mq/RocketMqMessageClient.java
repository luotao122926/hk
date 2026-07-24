package com.hk.message.channel.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.channel.thirdparty.ThirdPartyMessageException;
import com.hk.message.channel.thirdparty.ThirdPartyMessageProperties;
import com.hk.message.core.model.MessageEnvelope;
import jakarta.annotation.PreDestroy;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;

/**
 * RocketMQ 消息客户端。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
public class RocketMqMessageClient implements MessageMqClient {
    /**
     * RocketMQ 生产者。
     */
    private final DefaultMQProducer producer;

    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 发送超时时间。
     */
    private final long sendTimeoutMillis;

    /**
     * 创建并启动 RocketMQ 生产者。
     *
     * @param properties RocketMQ 配置
     * @param objectMapper JSON 序列化器
     */
    public RocketMqMessageClient(
            ThirdPartyMessageProperties.RocketMq properties,
            ObjectMapper objectMapper) throws Exception {
        if (properties.getNameServer() == null || properties.getNameServer().isBlank()) {
            throw new IllegalArgumentException("RocketMQ NameServer 不能为空");
        }
        this.objectMapper = objectMapper;
        this.sendTimeoutMillis = properties.getSendTimeoutMillis();
        this.producer = new DefaultMQProducer(properties.getProducerGroup());
        this.producer.setNamesrvAddr(properties.getNameServer());
        this.producer.start();
    }

    /**
     * 发送 RocketMQ 消息。
     *
     * @param topic 消息主题
     * @param envelope 消息信封
     */
    @Override
    public void send(String topic, MessageEnvelope envelope) {
        if (topic == null || topic.isBlank()) {
            throw new ThirdPartyMessageException("RocketMQ 消息主题不能为空");
        }
        try {
            byte[] body = objectMapper.writeValueAsBytes(envelope);
            Message message = new Message(topic, body);
            message.setKeys(envelope.getMessageId());
            message.setTags(envelope.getBusinessType());
            SendResult result = producer.send(message, sendTimeoutMillis);
            if (result == null || result.getSendStatus() == null
                    || !result.getSendStatus().name().equals("SEND_OK")) {
                throw new ThirdPartyMessageException("RocketMQ 消息发送失败");
            }
        } catch (ThirdPartyMessageException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ThirdPartyMessageException("RocketMQ 消息发送失败", exception);
        }
    }

    /**
     * 关闭 RocketMQ 生产者。
     */
    @PreDestroy
    public void shutdown() {
        producer.shutdown();
    }
}
