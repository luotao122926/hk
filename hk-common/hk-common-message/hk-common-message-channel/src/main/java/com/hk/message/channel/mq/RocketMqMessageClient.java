package com.hk.message.channel.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.channel.thirdparty.ThirdPartyMessageException;
import com.hk.message.core.model.MessageEnvelope;
import jakarta.annotation.PreDestroy;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_ENABLED;
import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_TRUE;
import static com.hk.message.channel.constant.MessageChannelConstants.ROCKET_MQ_PROPERTY_PREFIX;
import static com.hk.message.channel.constant.MessageChannelConstants.ROCKET_MQ_SEND_OK;
import static com.hk.message.channel.constant.MessageChannelConstants.ROCKET_MQ_SEND_TYPE;

/**
 * RocketMQ 消息客户端。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@Component
@ConditionalOnMissingBean(RocketMqMessageClient.class)
@ConditionalOnProperty(
        prefix = ROCKET_MQ_PROPERTY_PREFIX,
        name = PROPERTY_ENABLED,
        havingValue = PROPERTY_TRUE
)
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
     * RocketMQ 消息通道配置。
     */
    private final RocketMqMessageProperties properties;

    /**
     * 创建并启动 RocketMQ 生产者。
     *
     * @param properties RocketMQ 配置
     * @param objectMapper JSON 序列化器
     */
    public RocketMqMessageClient(
            RocketMqMessageProperties properties,
            ObjectMapper objectMapper) throws Exception {
        if (properties.getNameServer() == null || properties.getNameServer().isBlank()) {
            throw new IllegalArgumentException("RocketMQ NameServer 不能为空");
        }
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.sendTimeoutMillis = properties.getSendTimeoutMillis();
        this.producer = new DefaultMQProducer(properties.getProducerGroup());
        this.producer.setNamesrvAddr(properties.getNameServer());
        this.producer.start();
    }

    /**
     * 获取 RocketMQ 发送类型。
     *
     * @return RocketMQ 发送类型
     */
    @Override
    public String getSendType() {
        return ROCKET_MQ_SEND_TYPE;
    }

    /**
     * 发送 RocketMQ 消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        try {
            String topic = properties.resolveTopic(envelope.getTopic());
            byte[] body = objectMapper.writeValueAsBytes(envelope);
            Message message = new Message(topic, body);
            message.setKeys(envelope.getMessageId());
            message.setTags(envelope.getBusinessType());
            SendResult result = producer.send(message, sendTimeoutMillis);
            if (result == null || result.getSendStatus() == null
                    || !result.getSendStatus().name().equals(ROCKET_MQ_SEND_OK)) {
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
