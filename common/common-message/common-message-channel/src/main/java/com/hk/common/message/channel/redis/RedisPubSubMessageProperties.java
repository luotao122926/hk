package com.hk.common.message.channel.redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.hk.common.message.channel.constant.MessageChannelConstants.REDIS_CHANNEL_PREFIX;
import static com.hk.common.message.channel.constant.MessageChannelConstants.REDIS_PROPERTY_PREFIX;

/**
 * Redis 发布订阅消息配置。
 *
 * @author hk
 * @date 2026-07-28 17:14:50
 */
@Setter
@Getter
@ConfigurationProperties(prefix = REDIS_PROPERTY_PREFIX)
public class RedisPubSubMessageProperties {

    /**
     * 是否启用 Redis 入站消费者。
     */
    private boolean consumerEnabled;

    /**
     * 消息频道统一前缀。
     */
    private String channelPrefix = REDIS_CHANNEL_PREFIX;

    /**
     * 逻辑主题与 Redis 物理主题的映射。
     */
    private Map<String, String> topicMappings = new HashMap<>();

    /**
     * Redis 入站消费者订阅的物理主题列表。
     */
    private List<String> consumerTopics = new ArrayList<>();

    /**
     * 根据业务主题生成 Redis 发布频道。
     *
     * @param topic 业务消息主题
     * @return Redis 发布频道
     */
    public String resolveChannel(String topic) {
        validateChannelPrefix();
        return channelPrefix + resolveTopic(topic);
    }

    /**
     * 将逻辑主题解析为 Redis 物理主题，未配置映射时使用显式传入的主题。
     *
     * @param logicalTopic 逻辑消息主题
     * @return Redis 物理主题
     */
    public String resolveTopic(String logicalTopic) {
        if (logicalTopic == null || logicalTopic.isBlank()) {
            throw new IllegalStateException("Redis 消息逻辑主题不能为空");
        }
        String normalizedTopic = logicalTopic.trim();
        String mappedTopic = topicMappings.get(normalizedTopic);
        return mappedTopic == null || mappedTopic.isBlank() ? normalizedTopic : mappedTopic.trim();
    }

    /**
     * 获取逻辑主题显式映射的 Redis 物理主题。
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

    /**
     * 获取 Redis 消费者需要订阅的完整频道列表。
     *
     * @return Redis 完整订阅频道列表
     */
    public List<String> resolveConsumerChannels() {
        validateChannelPrefix();
        if (consumerTopics == null || consumerTopics.isEmpty()
                || consumerTopics.stream().anyMatch(topic -> topic == null || topic.isBlank())) {
            throw new IllegalStateException("Redis 消费物理主题不能为空");
        }
        return consumerTopics.stream()
                .map(String::trim)
                .distinct()
                .map(topic -> channelPrefix + topic)
                .toList();
    }

    /**
     * 校验 Redis 消息频道统一前缀。
     */
    private void validateChannelPrefix() {
        if (channelPrefix == null || channelPrefix.isBlank()) {
            throw new IllegalStateException("Redis 消息频道前缀不能为空");
        }
    }
}
