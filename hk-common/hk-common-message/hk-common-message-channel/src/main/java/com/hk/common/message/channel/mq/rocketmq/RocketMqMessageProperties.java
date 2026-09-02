package com.hk.common.message.channel.mq.rocketmq;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.hk.common.message.channel.constant.MessageChannelConstants.*;

/**
 * RocketMQ 消息通道配置。
 *
 * @author hk
 * @date 2026-07-30 14:43:57
 */
@Setter
@Getter
@ConfigurationProperties(prefix = ROCKET_MQ_PROPERTY_PREFIX)
public class RocketMqMessageProperties {

    /**
     * 是否启用 RocketMQ 消息通道。
     */
    private boolean enabled;

    /**
     * 是否启用 RocketMQ 入站消费者。
     */
    private boolean consumerEnabled;

    /**
     * NameServer 地址。
     */
    private String nameServer;

    /**
     * 获取 NameServer 地址；未配置时按环境变量和本地默认地址解析。
     *
     * @return NameServer 地址
     */
    public String getNameServer() {
        if (nameServer != null && !nameServer.isBlank()) {
            return nameServer.trim();
        }
        String environmentValue = System.getenv("ROCKETMQ_NAME_SERVER");
        return environmentValue == null || environmentValue.isBlank()
                ? "localhost:9876"
                : environmentValue.trim();
    }

    /**
     * 生产者组名称。
     */
    private String producerGroup = ROCKET_MQ_DEFAULT_PRODUCER_GROUP;

    /**
     * 消费者组名称。
     */
    private String consumerGroup = ROCKET_MQ_DEFAULT_CONSUMER_GROUP;

    /**
     * 入站消费者订阅的主题列表。
     */
    private List<String> consumerTopics = new ArrayList<>();

    /**
     * 逻辑主题与 RocketMQ 物理主题的映射。
     */
    private Map<String, String> topicMappings = new HashMap<>();

    /**
     * 入站消费者订阅的消息标签表达式。
     */
    private String consumerTagExpression = ROCKET_MQ_ALL_TAGS;

    /**
     * 发送超时时间，单位毫秒。
     */
    private long sendTimeoutMillis = ROCKET_MQ_DEFAULT_SEND_TIMEOUT_MILLIS;

    /**
     * 将逻辑主题解析为 RocketMQ 物理主题，未配置映射时使用显式传入的主题。
     *
     * @param logicalTopic 逻辑消息主题
     * @return RocketMQ 物理主题
     */
    public String resolveTopic(String logicalTopic) {
        if (logicalTopic == null || logicalTopic.isBlank()) {
            throw new IllegalStateException("RocketMQ 消息逻辑主题不能为空");
        }
        String normalizedTopic = logicalTopic.trim();
        String mappedTopic = topicMappings.get(normalizedTopic);
        return mappedTopic == null || mappedTopic.isBlank() ? normalizedTopic : mappedTopic.trim();
    }

    /**
     * 获取逻辑主题显式映射的 RocketMQ 物理主题。
     *
     * @param logicalTopic 逻辑消息主题
     * @return 已配置的物理主题，未配置时返回空
     */
    public String findMappedTopic(String logicalTopic) {
        if (logicalTopic == null || logicalTopic.isBlank()) {
            return null;
        }
        String mappedTopic = topicMappings.get(logicalTopic.trim());
        return mappedTopic == null || mappedTopic.isBlank() ? null : mappedTopic.trim();
    }
}
