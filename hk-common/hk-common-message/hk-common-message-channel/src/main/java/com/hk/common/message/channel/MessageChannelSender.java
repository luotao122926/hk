package com.hk.common.message.channel;

import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;

/**
 * 一级消息通道下的次级发送器扩展接口。
 *
 * @author hk
 * @date 2026-07-29 11:10:00
 */
public interface MessageChannelSender {

    /**
     * 获取发送器所属的一级消息通道。
     *
     * @return 一级消息通道类型
     */
    MessageChannelType getChannelType();

    /**
     * 获取当前具体发送实现的类型编码。
     *
     * @return 发送实现类型编码
     */
    String getSendType();

    /**
     * 使用具体中间件或第三方客户端发送消息。
     *
     * @param envelope 消息信封
     */
    void send(MessageEnvelope envelope);
}
