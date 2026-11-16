package com.hk.common.message.core.enums;

import lombok.Getter;

/**
 * 消息物理投递状态。
 *
 * @author hk
 * @date 2026-07-29 15:30:00
 */
@Getter
public enum MessageSendStatus {

    /**
     * 等待发送。
     */
    PENDING("0"),

    /**
     * 发送成功。
     */
    SUCCESS("1"),

    /**
     * 发送失败。
     */
    FAILED("2"),

    /**
     * 正在发送。
     */
    SENDING("3");

    /**
     * 数据库存储编码。
     */
    private final String code;

    /**
     * 创建消息发送状态。
     *
     * @param code 数据库存储编码
     */
    MessageSendStatus(String code) {
        this.code = code;
    }
}
