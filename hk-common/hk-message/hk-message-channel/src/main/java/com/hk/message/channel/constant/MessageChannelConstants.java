package com.hk.message.channel.constant;

/**
 * 消息通道模块常量定义。
 *
 * @author hk
 * @date 2026-07-29 00:00:00
 */
public final class MessageChannelConstants {

    /**
     * Redis 消息配置前缀。
     */
    public static final String REDIS_PROPERTY_PREFIX = "hk.message.redis";

    /**
     * 本地消息配置前缀。
     */
    public static final String LOCAL_PROPERTY_PREFIX = "hk.message.local";

    /**
     * 第三方消息配置前缀。
     */
    public static final String THIRD_PARTY_PROPERTY_PREFIX = "hk.message.third-party";

    /**
     * 飞书消息配置前缀。
     */
    public static final String FEISHU_PROPERTY_PREFIX = "hk.message.third-party.feishu";

    /**
     * 企业微信消息配置前缀。
     */
    public static final String WECHAT_WORK_PROPERTY_PREFIX = "hk.message.third-party.wechat-work";

    /**
     * 钉钉消息配置前缀。
     */
    public static final String DING_TALK_PROPERTY_PREFIX = "hk.message.third-party.ding-talk";

    /**
     * RocketMQ 消息配置前缀。
     */
    public static final String ROCKET_MQ_PROPERTY_PREFIX = "hk.message.third-party.rocket-mq";

    /**
     * 配置启用字段名称。
     */
    public static final String PROPERTY_ENABLED = "enabled";

    /**
     * 配置启用字段值。
     */
    public static final String PROPERTY_TRUE = "true";

    /**
     * MQ 默认发送类型。
     */
    public static final String DEFAULT_MQ_SEND_TYPE = "default";

    /**
     * 短信默认发送类型。
     */
    public static final String DEFAULT_SMS_SEND_TYPE = "defaultSms";

    /**
     * 邮件默认发送类型。
     */
    public static final String DEFAULT_MAIL_SEND_TYPE = "springMail";

    /**
     * 飞书发送类型。
     */
    public static final String FEISHU_SEND_TYPE = "feishu";

    /**
     * 企业微信发送类型。
     */
    public static final String WECHAT_WORK_SEND_TYPE = "wechatWork";

    /**
     * 钉钉发送类型。
     */
    public static final String DING_TALK_SEND_TYPE = "dingTalk";

    /**
     * RocketMQ 发送类型。
     */
    public static final String ROCKET_MQ_SEND_TYPE = "rocketmq";

    /**
     * Redis 消息频道默认前缀。
     */
    public static final String REDIS_CHANNEL_PREFIX = "hk:message:";

    /**
     * Redis 消息频道默认主题。
     */
    public static final String REDIS_DEFAULT_TOPIC = "default";

    /**
     * Redis 消息频道订阅通配后缀。
     */
    public static final String REDIS_CHANNEL_PATTERN_SUFFIX = "*";

    /**
     * 本地消息执行器线程名称前缀。
     */
    public static final String LOCAL_EXECUTOR_THREAD_NAME_PREFIX = "hk-message-local-";

    /**
     * 本地消息通道不执行自动重试时的占位延迟毫秒数。
     */
    public static final long LOCAL_RETRY_DISABLED_DELAY_MILLIS = 0L;

    /**
     * MQ 重试基础延迟毫秒数。
     */
    public static final long MQ_RETRY_BASE_DELAY_MILLIS = 1000L;

    /**
     * MQ 重试最大延迟毫秒数。
     */
    public static final long MQ_RETRY_MAX_DELAY_MILLIS = 10000L;

    /**
     * Redis 重试基础延迟毫秒数。
     */
    public static final long REDIS_RETRY_BASE_DELAY_MILLIS = 1000L;

    /**
     * Redis 重试最大延迟毫秒数。
     */
    public static final long REDIS_RETRY_MAX_DELAY_MILLIS = 10000L;

    /**
     * 短信重试基础延迟毫秒数。
     */
    public static final long SMS_RETRY_BASE_DELAY_MILLIS = 3000L;

    /**
     * 短信重试最大延迟毫秒数。
     */
    public static final long SMS_RETRY_MAX_DELAY_MILLIS = 20000L;

    /**
     * 邮件重试基础延迟毫秒数。
     */
    public static final long MAIL_RETRY_BASE_DELAY_MILLIS = 5000L;

    /**
     * 邮件重试最大延迟毫秒数。
     */
    public static final long MAIL_RETRY_MAX_DELAY_MILLIS = 30000L;

    /**
     * 第三方消息重试基础延迟毫秒数。
     */
    public static final long THIRD_PARTY_RETRY_BASE_DELAY_MILLIS = 5000L;

    /**
     * 第三方消息重试最大延迟毫秒数。
     */
    public static final long THIRD_PARTY_RETRY_MAX_DELAY_MILLIS = 30000L;

    /**
     * 最小发送重试次数。
     */
    public static final int MIN_SEND_RETRY_COUNT = 1;

    /**
     * RocketMQ 默认生产者组。
     */
    public static final String ROCKET_MQ_DEFAULT_PRODUCER_GROUP = "hk-message-producer";

    /**
     * 第三方通道默认发送超时毫秒数。
     */
    public static final long THIRD_PARTY_DEFAULT_SEND_TIMEOUT_MILLIS = 3000L;

    /**
     * RocketMQ 发送成功状态。
     */
    public static final String ROCKET_MQ_SEND_OK = "SEND_OK";

    /**
     * 禁止实例化消息通道常量类。
     */
    private MessageChannelConstants() {
    }
}
