package com.hk.common.message.core.enums;

/**
 * 消息消费模式。
 *
 * @author hk
 * @date 2026-07-30 11:48:19
 */
public enum MessageConsumeMode {

    /**
     * 普通消费模式，由消费状态网关保证跨实例唯一消费。
     */
    NORMAL,

    /**
     * 广播消费模式，每个收到消息的服务实例均独立执行消费者。
     */
    BROADCAST
}
