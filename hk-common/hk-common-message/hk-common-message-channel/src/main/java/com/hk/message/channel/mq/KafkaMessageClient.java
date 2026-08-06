package com.hk.message.channel.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.model.MessageEnvelope;
import jakarta.annotation.PreDestroy;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_PROPERTY_PREFIX;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_SEND_TYPE;
import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_ENABLED;
import static com.hk.message.channel.constant.MessageChannelConstants.PROPERTY_TRUE;

/**
 * Kafka 消息发送客户端。
 *
 * @author hk
 * @date 2026-08-05 15:20:00
 */
@Component
@ConditionalOnClass(KafkaProducer.class)
@ConditionalOnProperty(
        prefix = KAFKA_PROPERTY_PREFIX,
        name = PROPERTY_ENABLED,
        havingValue = PROPERTY_TRUE
)
public class KafkaMessageClient implements MessageMqClient {

    /**
     * Kafka 生产者。
     */
    private final KafkaProducer<String, byte[]> producer;

    /**
     * Kafka 子通道配置。
     */
    private final KafkaMessageProperties properties;

    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建 Kafka 消息发送客户端。
     *
     * @param properties Kafka 子通道配置
     * @param objectMapper JSON 序列化器
     */
    public KafkaMessageClient(KafkaMessageProperties properties, ObjectMapper objectMapper) {
        validate(properties);
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.producer = new KafkaProducer<>(createProducerProperties(properties));
    }

    /**
     * 获取 Kafka 发送类型。
     *
     * @return Kafka 发送类型
     */
    @Override
    public String getSendType() {
        return KAFKA_SEND_TYPE;
    }

    /**
     * 将消息信封发送到 Kafka 主题。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        try {
            MessageEnvelope normalizedEnvelope = normalizeGroup(envelope);
            String topic = properties.resolveTopic(normalizedEnvelope.getTopic());
            byte[] body = objectMapper.writeValueAsBytes(normalizedEnvelope);
            ProducerRecord<String, byte[]> record = new ProducerRecord<>(
                    topic, normalizedEnvelope.getGroup(), body);
            RecordMetadata metadata = producer.send(record)
                    .get(properties.getSendTimeoutMillis(), TimeUnit.MILLISECONDS);
            if (metadata == null) {
                throw new IllegalStateException("Kafka 消息发送未返回确认结果");
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Kafka 消息发送失败", exception);
        }
    }

    /**
     * 校验显式启用的 Kafka 生产者配置。
     *
     * @param properties Kafka 子通道配置
     */
    private void validate(KafkaMessageProperties properties) {
        properties.resolveBootstrapServers();
        if (properties.getProducerClientId() == null || properties.getProducerClientId().isBlank()) {
            throw new IllegalArgumentException("Kafka producer-client-id 不能为空");
        }
        if (properties.getSendTimeoutMillis() <= 0L) {
            throw new IllegalArgumentException("Kafka send-timeout-millis 必须大于 0");
        }
    }

    /**
     * 创建不启用客户端自动重试的 Kafka 生产者配置。
     *
     * @param properties Kafka 子通道配置
     * @return Kafka 生产者配置
     */
    private Map<String, Object> createProducerProperties(KafkaMessageProperties properties) {
        Map<String, Object> configs = new HashMap<>();
        configs.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, properties.resolveBootstrapServers());
        configs.put(ProducerConfig.CLIENT_ID_CONFIG, properties.getProducerClientId().trim());
        configs.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configs.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);
        configs.put(ProducerConfig.ACKS_CONFIG, "all");
        configs.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, false);
        configs.put(ProducerConfig.RETRIES_CONFIG, 0);
        configs.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, properties.getSendTimeoutMillis());
        return configs;
    }

    /**
     * 关闭 Kafka 生产者并释放网络资源。
     */
    @PreDestroy
    public void shutdown() {
        producer.close(Duration.ofSeconds(5));
    }
}
