package com.hk.message.spring;

import com.hk.message.core.model.MessageEnvelope;

/**
 * Spring 本地消息事件。
 *
 * @author hk
 * @date 2026-07-28 16:59:10
 */
public class LocalMessageEvent {
    /**
     * 需要在当前应用进程内分发的消息信封。
     */
    private final MessageEnvelope envelope;

    /**
     * 创建 Spring 本地消息事件。
     *
     * @param envelope 消息信封
     */
    public LocalMessageEvent(MessageEnvelope envelope) {
        this.envelope = envelope;
    }

    /**
     * 获取消息信封。
     *
     * @return 消息信封
     */
    public MessageEnvelope getEnvelope() {
        return envelope;
    }
}
