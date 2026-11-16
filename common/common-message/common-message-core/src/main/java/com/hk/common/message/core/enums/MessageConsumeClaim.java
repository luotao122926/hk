package com.hk.common.message.core.enums;

/**
 * 消息物理投递消费领取结果。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public enum MessageConsumeClaim {
    /**
     * 已获得消费处理权。
     */
    ACQUIRED,

    /**
     * 当前投递不需要消费。
     */
    NOT_REQUIRED,

    /**
     * 当前投递已被领取或处理。
     */
    DUPLICATE
}
