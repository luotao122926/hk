package com.hk.message.channel.strategy;

import com.hk.message.core.enums.MessageChannelType;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 消息客户端发送策略注册器。
 *
 * @author hk
 * @date 2026-07-24 21:00:00
 */
public class MessageClientStrategyRegistry {
    /**
     * 按通道类型索引的发送策略。
     */
    private final Map<MessageChannelType, MessageClientStrategy> strategies = new EnumMap<>(MessageChannelType.class);

    /**
     * 创建消息客户端发送策略注册器。
     *
     * @param strategyList 策略列表
     */
    public MessageClientStrategyRegistry(List<MessageClientStrategy> strategyList) {
        if (strategyList == null) {
            return;
        }
        for (MessageClientStrategy strategy : strategyList) {
            register(strategy);
        }
    }

    /**
     * 判断指定通道是否存在发送策略。
     *
     * @param channelType 消息通道类型
     * @return 是否存在发送策略
     */
    public boolean hasStrategy(MessageChannelType channelType) {
        return strategies.containsKey(channelType);
    }

    /**
     * 获取指定通道的发送策略。
     *
     * @param channelType 消息通道类型
     * @return 发送策略
     */
    public MessageClientStrategy getStrategy(MessageChannelType channelType) {
        MessageClientStrategy strategy = strategies.get(channelType);
        if (strategy == null) {
            throw new IllegalStateException("未找到消息发送策略：" + channelType);
        }
        return strategy;
    }

    /**
     * 注册单个发送策略。
     *
     * @param strategy 发送策略
     */
    private void register(MessageClientStrategy strategy) {
        if (strategy == null || strategy.getChannelType() == null) {
            return;
        }
        MessageClientStrategy oldStrategy = strategies.putIfAbsent(strategy.getChannelType(), strategy);
        if (oldStrategy != null) {
            throw new IllegalStateException("消息通道存在重复发送策略：" + strategy.getChannelType());
        }
    }
}
