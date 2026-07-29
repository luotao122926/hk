package com.hk.message.core.constant;

/**
 * 消息核心模块常量定义。
 *
 * @author hk
 * @date 2026-07-29 00:00:00
 */
public final class MessageCoreConstants {

    /**
     * 空字符串默认值。
     */
    public static final String EMPTY = "";

    /**
     * 默认消息内容表达式。
     */
    public static final String DEFAULT_PAYLOAD_EXPRESSION = "#result";

    /**
     * 默认条件表达式。
     */
    public static final String DEFAULT_CONDITION_EXPRESSION = "true";

    /**
     * 链路追踪标识变量名称。
     */
    public static final String TRACE_ID = "traceId";

    /**
     * 默认事务提交后发送标识。
     */
    public static final boolean DEFAULT_AFTER_COMMIT = true;

    /**
     * 默认最大重试次数。
     */
    public static final int DEFAULT_MAX_RETRIES = 3;

    /**
     * 默认不启用自动重试。
     */
    public static final boolean DEFAULT_ALLOW_RETRY = false;

    /**
     * 默认启用消息消费幂等控制。
     */
    public static final boolean DEFAULT_IDEMPOTENT = true;

    /**
     * 默认重试次数。
     */
    public static final int DEFAULT_RETRY_COUNT = 0;

    /**
     * 每次失败后的重试次数增量。
     */
    public static final int RETRY_COUNT_INCREMENT = 1;

    /**
     * 最小重试次数。
     */
    public static final int MIN_RETRY_COUNT = 0;

    /**
     * 错误信息最大保存长度。
     */
    public static final int ERROR_MESSAGE_MAX_LENGTH = 2000;

    /**
     * 毫秒转换为纳秒的倍数。
     */
    public static final long MILLIS_TO_NANOS = 1_000_000L;

    /**
     * 统一发送队列线程名称前缀。
     */
    public static final String RETRY_THREAD_NAME_PREFIX = "hk-message-retry-";

    /**
     * 禁止实例化消息核心常量类。
     */
    private MessageCoreConstants() {
    }
}
