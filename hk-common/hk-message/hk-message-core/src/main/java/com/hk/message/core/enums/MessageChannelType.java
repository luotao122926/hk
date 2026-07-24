package com.hk.message.core.enums;

/**
 * 消息发送通道类型。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public enum MessageChannelType {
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
     * Redis Streams 通道。
     */
    REDIS,
    /**
     * 飞书机器人通道。
     */
    FEISHU,
    /**
     * 企业微信机器人通道。
     */
    WECHAT_WORK,
    /**
     * 钉钉机器人通道。
     */
    DINGTALK
}
