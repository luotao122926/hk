package com.hk.message.channel.sms;

import com.hk.message.channel.strategy.AbstractMessageClientStrategy;
import com.hk.message.channel.strategy.MessageConcreteSender;
import com.hk.message.core.enums.MessageChannelType;

import java.util.List;

/**
 * 短信通道消息策略。
 *
 * @author hk
 * @date 2026-07-24 22:00:00
 */
public class SmsMessageStrategy extends AbstractMessageClientStrategy {
    /**
     * 创建短信通道消息策略。
     *
     * @param senderList 具体发送器列表
     */
    public SmsMessageStrategy(List<MessageConcreteSender> senderList) {
        super(MessageChannelType.SMS, senderList, 3000L, 20000L);
    }
}
