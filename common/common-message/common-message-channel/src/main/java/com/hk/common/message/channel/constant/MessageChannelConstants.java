package com.hk.common.message.channel.constant;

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
    public static final String ROCKET_MQ_PROPERTY_PREFIX = "hk.message.mq";

    /**
     * Kafka 消息配置前缀。
     */
    public static final String KAFKA_PROPERTY_PREFIX = "hk.message.mq.kafka";

    /**
     * 配置启用字段名称。
     */
    public static final String PROPERTY_ENABLED = "enabled";

    /**
     * 配置启用字段值。
     */
    public static final String PROPERTY_TRUE = "true";

    /**
     * RocketMQ 消费者启用字段名称。
     */
    public static final String ROCKET_MQ_CONSUMER_ENABLED_PROPERTY = "consumer-enabled";

    /**
     * Kafka 消费者启用字段名称。
     */
    public static final String KAFKA_CONSUMER_ENABLED_PROPERTY = "consumer-enabled";

    /**
     * Redis 消费者启用字段名称。
     */
    public static final String REDIS_CONSUMER_ENABLED_PROPERTY = "consumer-enabled";

    /**
     * RocketMQ 默认发送超时时间，单位毫秒。
     */
    public static final long ROCKET_MQ_DEFAULT_SEND_TIMEOUT_MILLIS = 3000L;

    /**
     * Kafka 默认发送超时时间，单位毫秒。
     */
    public static final long KAFKA_DEFAULT_SEND_TIMEOUT_MILLIS = 3000L;

    /**
     * Kafka 默认消费轮询超时时间，单位毫秒。
     */
    public static final long KAFKA_DEFAULT_POLL_TIMEOUT_MILLIS = 1000L;

    /**
     * Kafka 消费失败后的默认退避时间，单位毫秒。
     */
    public static final long KAFKA_DEFAULT_CONSUME_BACKOFF_MILLIS = 1000L;

    /**
     * MQ 默认发送类型。
     */
    public static final String DEFAULT_MQ_SEND_TYPE = "default";

    /**
     * 第三方 webhook 成功响应编码。
     */
    public static final String THIRD_PARTY_SUCCESS_CODE = "0";

    /**
     * 短信默认发送类型。
     */
    public static final String DEFAULT_SMS_SEND_TYPE = "defaultSms";

    /**
     * 邮件默认发送类型。
     */
    public static final String DEFAULT_MAIL_SEND_TYPE = "springMail";

    /**
     * Spring Event 本地消息发送类型。
     */
    public static final String LOCAL_SPRING_EVENT_SEND_TYPE = "springEvent";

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
     * Kafka 发送类型。
     */
    public static final String KAFKA_SEND_TYPE = "kafka";

    /**
     * Redis 消息频道默认前缀。
     */
    public static final String REDIS_CHANNEL_PREFIX = "hk:message:";

    /**
     * Redis 发布订阅发送类型。
     */
    public static final String REDIS_PUB_SUB_SEND_TYPE = "redisPubSub";

    /**
     * 本地消息执行器线程名称前缀。
     */
    public static final String LOCAL_EXECUTOR_THREAD_NAME_PREFIX = "hk-message-local-";

    /**
     * RocketMQ 默认生产者组。
     */
    public static final String ROCKET_MQ_DEFAULT_PRODUCER_GROUP = "hk-message-producer";

    /**
     * RocketMQ 默认消费者组。
     */
    public static final String ROCKET_MQ_DEFAULT_CONSUMER_GROUP = "hk-message-consumer";

    /**
     * Kafka 默认生产者客户端标识。
     */
    public static final String KAFKA_DEFAULT_PRODUCER_CLIENT_ID = "hk-message-kafka-producer";

    /**
     * Kafka 默认消费者客户端标识。
     */
    public static final String KAFKA_DEFAULT_CONSUMER_CLIENT_ID = "hk-message-kafka-consumer";

    /**
     * Kafka 默认消费者组。
     */
    public static final String KAFKA_DEFAULT_CONSUMER_GROUP = "hk-message-kafka-consumer";

    /**
     * Kafka 默认偏移量重置策略。
     */
    public static final String KAFKA_DEFAULT_AUTO_OFFSET_RESET = "latest";

    /**
     * Kafka 消费线程名称前缀。
     */
    public static final String KAFKA_CONSUMER_THREAD_NAME_PREFIX = "hk-message-kafka-";

    /**
     * RocketMQ 全部消息标签表达式。
     */
    public static final String ROCKET_MQ_ALL_TAGS = "*";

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
