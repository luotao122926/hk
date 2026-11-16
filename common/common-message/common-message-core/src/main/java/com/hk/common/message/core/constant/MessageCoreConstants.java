package com.hk.common.message.core.constant;

import com.hk.common.core.trace.TraceContext;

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
    public static final String TRACE_ID = TraceContext.TRACE_ID;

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
     * 发件箱发送中状态编码。
     */
    public static final String SEND_STATUS_SENDING = "3";

    /**
     * 发件箱发送成功状态编码。
     */
    public static final String SEND_STATUS_SUCCESS = "1";

    /**
     * 发件箱发送失败状态编码。
     */
    public static final String SEND_STATUS_FAILED = "2";

    /**
     * 消费待处理状态。
     */
    public static final String CONSUME_STATUS_PENDING = "PENDING";

    /**
     * 消费处理中状态。
     */
    public static final String CONSUME_STATUS_PROCESSING = "PROCESSING";

    /**
     * 消费无需处理状态。
     */
    public static final String CONSUME_STATUS_NOT_REQUIRED = "NOT_REQUIRED";

    /**
     * 消费成功状态。
     */
    public static final String CONSUME_STATUS_SUCCESS = "SUCCESS";

    /**
     * 消费失败状态。
     */
    public static final String CONSUME_STATUS_FAILED = "FAILED";

    /**
     * 消费重复状态。
     */
    public static final String CONSUME_STATUS_DUPLICATE = "DUPLICATE";

    /**
     * 消费记录成功状态。
     */
    public static final String CONSUME_RECORD_SUCCESS = "1";

    /**
     * 消费记录失败状态。
     */
    public static final String CONSUME_RECORD_FAILED = "2";

    /**
     * 数据启用状态。
     */
    public static final String ENABLED_STATUS = "0";

    /**
     * 禁止实例化消息核心常量类。
     */
    private MessageCoreConstants() {
    }
}
