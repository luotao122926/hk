package com.hk.message.channel.mail;

import com.hk.message.channel.strategy.AbstractMessageClientStrategy;
import com.hk.message.channel.strategy.MessageConcreteSender;
import com.hk.message.core.enums.MessageChannelType;

import java.util.List;

/**
 * 邮件通道消息策略。
 *
 * @author hk
 * @date 2026-07-24 22:00:00
 */
public class MailMessageStrategy extends AbstractMessageClientStrategy {
    /**
     * 创建邮件通道消息策略。
     *
     * @param senderList 具体发送器列表
     */
    public MailMessageStrategy(List<MessageConcreteSender> senderList) {
        super(MessageChannelType.MAIL, senderList, 5000L, 30000L);
    }
}
