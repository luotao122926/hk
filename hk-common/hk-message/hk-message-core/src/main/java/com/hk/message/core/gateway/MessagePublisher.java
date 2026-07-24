package com.hk.message.core.gateway;

import com.hk.message.core.model.MessageCommand;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 消息发布接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessagePublisher {
    /**
     * 发布消息。
     *
     * @param command 消息命令
     */
    void publish(MessageCommand command);

    /**
     * 重发已有消息。
     *
     * @param envelope 消息信封
     */
    void resend(MessageEnvelope envelope);
}
