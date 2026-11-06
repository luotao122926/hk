package com.hk.common.message.core.enums;

/**
 * 统一消息消费执行结果。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public enum MessageConsumeResult {
    /**
     * 消费成功。
     */
    SUCCESS,

    /**
     * 消费失败。
     */
    FAILED,

    /**
     * 不需要消费。
     */
    NOT_REQUIRED,

    /**
     * 重复消费。
     */
    DUPLICATE
}
