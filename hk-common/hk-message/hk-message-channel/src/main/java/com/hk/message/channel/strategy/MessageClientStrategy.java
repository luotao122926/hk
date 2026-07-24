package com.hk.message.channel.strategy;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 消息客户端发送策略接口。
 *
 * @author hk
 * @date 2026-07-24 21:00:00
 */
public interface MessageClientStrategy {
    /**
     * 获取策略支持的消息通道类型。
     *
     * @return 消息通道类型
     */
    MessageChannelType getChannelType();

    /**
     * 发送消息。
     *
     * @param envelope 消息信封
     */
    void send(MessageEnvelope envelope);

    /**
     * 计算下一次重试等待时间。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    default long nextRetryDelayMillis(int retryCount) {
        return Math.min(30000L, 3000L * Math.max(1, retryCount));
    }
}
