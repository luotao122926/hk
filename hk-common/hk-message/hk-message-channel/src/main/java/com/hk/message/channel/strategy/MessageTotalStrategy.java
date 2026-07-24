package com.hk.message.channel.strategy;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 消息总分发策略。
 *
 * @author hk
 * @date 2026-07-24 21:30:00
 */
public class MessageTotalStrategy {
    /**
     * 模块策略注册器。
     */
    private final MessageClientStrategyRegistry strategyRegistry;

    /**
     * 创建消息总分发策略。
     *
     * @param strategyRegistry 模块策略注册器
     */
    public MessageTotalStrategy(MessageClientStrategyRegistry strategyRegistry) {
        this.strategyRegistry = strategyRegistry;
    }

    /**
     * 按通道类型分发消息到模块策略。
     *
     * @param channelType 消息通道类型
     * @param envelope 消息信封
     */
    public void send(MessageChannelType channelType, MessageEnvelope envelope) {
        strategyRegistry.getStrategy(channelType).send(envelope);
    }

    /**
     * 按通道类型计算下一次重试等待时间。
     *
     * @param channelType 消息通道类型
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    public long nextRetryDelayMillis(MessageChannelType channelType, int retryCount) {
        return strategyRegistry.getStrategy(channelType).nextRetryDelayMillis(retryCount);
    }

    /**
     * 校验通道是否存在可用模块策略。
     *
     * @param channelType 消息通道类型
     */
    public void checkStrategy(MessageChannelType channelType) {
        strategyRegistry.getStrategy(channelType);
    }
}
