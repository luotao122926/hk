package com.hk.message.channel.strategy;

import com.hk.message.channel.retry.AbstractRetryingMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;

/**
 * 基于策略注册器分发的消息通道。
 *
 * @author hk
 * @date 2026-07-24 21:00:00
 */
public class StrategyDispatchMessageChannel extends AbstractRetryingMessageChannel {
    /**
     * 当前通道类型。
     */
    private final MessageChannelType channelType;

    /**
     * 消息总分发策略。
     */
    private final MessageTotalStrategy totalStrategy;

    /**
     * 创建策略分发消息通道。
     *
     * @param channelType 通道类型
     * @param totalStrategy 消息总分发策略
     * @param outboxGateway 发件箱回写网关
     */
    public StrategyDispatchMessageChannel(
            MessageChannelType channelType,
            MessageTotalStrategy totalStrategy,
            MessageOutboxGateway outboxGateway) {
        super(outboxGateway);
        this.channelType = channelType;
        this.totalStrategy = totalStrategy;
    }

    /**
     * 获取当前通道类型。
     *
     * @return 当前通道类型
     */
    @Override
    public MessageChannelType getType() {
        return channelType;
    }

    /**
     * 提交消息到通道重试队列。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        totalStrategy.checkStrategy(channelType);
        super.send(envelope);
    }

    /**
     * 执行一次真实发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    @Override
    protected void doSend(MessageEnvelope envelope) throws Exception {
        totalStrategy.send(channelType, envelope);
    }

    /**
     * 计算下一次重试等待时间。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return totalStrategy.nextRetryDelayMillis(channelType, retryCount);
    }
}
