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
     * 默认启用消息消费幂等控制。
     */
    public static final boolean DEFAULT_IDEMPOTENT = true;

    /**
     * 错误信息最大保存长度。
     */
    public static final int ERROR_MESSAGE_MAX_LENGTH = 2000;

    /**
     * 广播消息不参与集中式消费状态跟踪时使用的状态。
     */
    public static final String CONSUME_STATUS_NOT_TRACKED = "NOT_TRACKED";

    /**
     * MQ 默认消息分组标识。
     */
    public static final String DEFAULT_MQ_GROUP = "default";

    /**
     * 禁止实例化消息核心常量类。
     */
    private MessageCoreConstants() {
    }
}
