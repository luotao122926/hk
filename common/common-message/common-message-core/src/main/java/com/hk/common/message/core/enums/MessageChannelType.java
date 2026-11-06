package com.hk.common.message.core.enums;

/**
 * 消息发送通道类型。
 *
 * @author hk
 * @date 2026-07-28 17:05:49
 */
public enum MessageChannelType {
    /**
     * 当前应用进程内的本地消息通道。
     */
    LOCAL,
    /**
     * 消息队列通道。
     */
    MQ,
    /**
     * 电子邮件通道。
     */
    MAIL,
    /**
     * 短信通道。
     */
    SMS,
    /**
     * Redis 发布订阅通道。
     */
    REDIS,
    /**
     * 第三方外部消息通道。
     */
    THIRD_PARTY
}
