package com.hk.common.message.core.gateway;

import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.common.message.core.model.MessageEnvelope;

/**
 * 消息发布接口。
 *
 * @author hk
 * @date 2026-07-28 17:05:49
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

    /**
     * 判断指定消息通道是否已经注册。
     *
     * @param channelType 消息通道类型
     * @return 是否已经注册
     */
    boolean hasChannel(MessageChannelType channelType);
}
