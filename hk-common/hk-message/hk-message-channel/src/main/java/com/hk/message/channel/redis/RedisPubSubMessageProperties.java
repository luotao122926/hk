package com.hk.message.channel.redis;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Redis 发布订阅消息配置。
 *
 * @author hk
 * @date 2026-07-28 17:14:50
 */
@ConfigurationProperties(prefix = "hk.message.redis")
public class RedisPubSubMessageProperties {

    /**
     * 消息频道统一前缀。
     */
    private String channelPrefix = "hk:message:";

    /**
     * 默认消息主题。
     */
    private String defaultTopic = "default";

    /**
     * 获取消息频道统一前缀。
     *
     * @return 消息频道统一前缀
     */
    public String getChannelPrefix() {
        return channelPrefix;
    }

    /**
     * 设置消息频道统一前缀。
     *
     * @param channelPrefix 消息频道统一前缀
     */
    public void setChannelPrefix(String channelPrefix) {
        this.channelPrefix = channelPrefix;
    }

    /**
     * 获取默认消息主题。
     *
     * @return 默认消息主题
     */
    public String getDefaultTopic() {
        return defaultTopic;
    }

    /**
     * 设置默认消息主题。
     *
     * @param defaultTopic 默认消息主题
     */
    public void setDefaultTopic(String defaultTopic) {
        this.defaultTopic = defaultTopic;
    }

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
        return channelPrefix + "*";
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
