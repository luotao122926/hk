package com.hk.message.channel.mq;

import com.hk.message.channel.strategy.AbstractMessageClientStrategy;
import com.hk.message.channel.strategy.MessageConcreteSender;
import com.hk.message.core.enums.MessageChannelType;

import java.util.List;

/**
 * MQ 通道消息策略。
 *
 * @author hk
 * @date 2026-07-24 22:00:00
 */
public class MqMessageStrategy extends AbstractMessageClientStrategy {
    /**
     * 创建 MQ 通道消息策略。
     *
     * @param senderList 具体发送器列表
     */
    public MqMessageStrategy(List<MessageConcreteSender> senderList) {
        super(MessageChannelType.MQ, senderList, 1000L, 10000L);
    }
}
