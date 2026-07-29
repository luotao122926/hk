package com.hk.message.channel.redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_CHANNEL_PATTERN_SUFFIX;
import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_CHANNEL_PREFIX;
import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_DEFAULT_TOPIC;
import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_PROPERTY_PREFIX;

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
     * 消息频道统一前缀。
     */
    private String channelPrefix = REDIS_CHANNEL_PREFIX;

    /**
     * 默认消息主题。
     */
    private String defaultTopic = REDIS_DEFAULT_TOPIC;

    /**
     * 根据业务主题生成 Redis 发布频道。
     *
     * @param topic 业务消息主题
     * @return Redis 发布频道
     */
    public String resolveChannel(String topic) {
        validateChannelPrefix();
        String actualTopic = topic == null || topic.isBlank() ? defaultTopic : topic;
        if (actualTopic == null || actualTopic.isBlank()) {
            throw new IllegalStateException("Redis 默认消息主题不能为空");
        }
        return channelPrefix + actualTopic;
    }

    /**
     * 获取 Redis 订阅频道模式。
     *
     * @return Redis 订阅频道模式
     */
    public String resolvePattern() {
        validateChannelPrefix();
        return channelPrefix + REDIS_CHANNEL_PATTERN_SUFFIX;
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
