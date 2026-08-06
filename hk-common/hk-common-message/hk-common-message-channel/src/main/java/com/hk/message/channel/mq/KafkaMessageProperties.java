package com.hk.message.channel.mq;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_DEFAULT_AUTO_OFFSET_RESET;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_DEFAULT_CONSUMER_CLIENT_ID;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_DEFAULT_CONSUMER_GROUP;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_DEFAULT_CONSUME_BACKOFF_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_DEFAULT_POLL_TIMEOUT_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_DEFAULT_PRODUCER_CLIENT_ID;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_DEFAULT_SEND_TIMEOUT_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.KAFKA_PROPERTY_PREFIX;

/**
 * Kafka 消息子通道配置。
 *
 * @author hk
 * @date 2026-08-05 15:20:00
 */
@Getter
@Setter
@ConfigurationProperties(prefix = KAFKA_PROPERTY_PREFIX)
public class KafkaMessageProperties {

    /**
     * 是否启用 Kafka 消息发送子通道。
     */
    private boolean enabled;

    /**
     * 是否启用 Kafka 入站消费者。
     */
    private boolean consumerEnabled;

    /**
     * Kafka 服务节点列表。
     */
    private List<String> bootstrapServers = new ArrayList<>();

    /**
     * Kafka 生产者客户端标识。
     */
    private String producerClientId = KAFKA_DEFAULT_PRODUCER_CLIENT_ID;

    /**
     * Kafka 消费者客户端标识。
     */
    private String consumerClientId = KAFKA_DEFAULT_CONSUMER_CLIENT_ID;

    /**
     * Kafka 消费者基础组名称。
     */
    private String consumerGroup = KAFKA_DEFAULT_CONSUMER_GROUP;

    /**
     * Kafka 消费实例稳定标识，广播消费时用于隔离消费者组。
     */
    private String consumerInstanceId;

    /**
     * 是否按实例隔离消费者组以支持广播消费。
     */
    private boolean broadcast = true;

    /**
     * Kafka 入站消费者订阅的物理主题列表。
     */
    private List<String> consumerTopics = new ArrayList<>();

    /**
     * 逻辑主题与 Kafka 物理主题的映射。
     */
    private Map<String, String> topicMappings = new HashMap<>();

    /**
     * Kafka 发送等待超时时间，单位毫秒。
     */
    private long sendTimeoutMillis = KAFKA_DEFAULT_SEND_TIMEOUT_MILLIS;

    /**
     * Kafka 消费轮询超时时间，单位毫秒。
     */
    private long pollTimeoutMillis = KAFKA_DEFAULT_POLL_TIMEOUT_MILLIS;

    /**
     * Kafka 消费失败后的退避时间，单位毫秒。
     */
    private long consumeBackoffMillis = KAFKA_DEFAULT_CONSUME_BACKOFF_MILLIS;

    /**
     * Kafka 无初始偏移量时的重置策略。
     */
    private String autoOffsetReset = KAFKA_DEFAULT_AUTO_OFFSET_RESET;

    /**
     * 获取 Kafka 服务节点连接字符串。
     *
     * @return Kafka 服务节点连接字符串
     */
    public String resolveBootstrapServers() {
        if (bootstrapServers == null || bootstrapServers.isEmpty()
                || bootstrapServers.stream().anyMatch(server -> server == null || server.isBlank())) {
            throw new IllegalArgumentException("Kafka bootstrap-servers 不能为空");
        }
        return String.join(",", bootstrapServers.stream().map(String::trim).toList());
    }

    /**
     * 将逻辑主题解析为 Kafka 物理主题。
     *
     * @param logicalTopic 逻辑消息主题
     * @return Kafka 物理主题
     */
    public String resolveTopic(String logicalTopic) {
        if (logicalTopic == null || logicalTopic.isBlank()) {
            throw new IllegalArgumentException("Kafka 消息逻辑主题不能为空");
        }
        String normalizedTopic = logicalTopic.trim();
        String mappedTopic = topicMappings.get(normalizedTopic);
        return mappedTopic == null || mappedTopic.isBlank() ? normalizedTopic : mappedTopic.trim();
    }

    /**
     * 获取经过校验的 Kafka 消费主题列表。
     *
     * @return Kafka 物理消费主题列表
     */
    public List<String> resolveConsumerTopics() {
        if (consumerTopics == null || consumerTopics.isEmpty()
                || consumerTopics.stream().anyMatch(topic -> topic == null || topic.isBlank())) {
            throw new IllegalArgumentException("Kafka 消费主题不能为空");
        }
        return consumerTopics.stream().map(String::trim).distinct().toList();
    }

    /**
     * 获取当前实例实际使用的 Kafka 消费者组。
     *
     * @return Kafka 消费者组
     */
    public String resolveConsumerGroup() {
        if (consumerGroup == null || consumerGroup.isBlank()) {
            throw new IllegalArgumentException("Kafka 消费者组不能为空");
        }
        if (!broadcast) {
            return consumerGroup.trim();
        }
        if (consumerInstanceId == null || consumerInstanceId.isBlank()) {
            throw new IllegalArgumentException("Kafka 广播消费必须配置 consumer-instance-id");
        }
        return consumerGroup.trim() + "-" + consumerInstanceId.trim();
    }

    /**
     * 获取用于客户端和线程命名的 Kafka 消费实例标识。
     *
     * @return Kafka 消费实例标识
     */
    public String resolveConsumerInstanceId() {
        return consumerInstanceId == null || consumerInstanceId.isBlank()
                ? "shared" : consumerInstanceId.trim();
    }
}
