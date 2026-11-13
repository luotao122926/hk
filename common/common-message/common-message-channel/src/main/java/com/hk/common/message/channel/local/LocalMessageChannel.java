package com.hk.common.message.channel.local;

import com.hk.common.message.channel.support.AbstractProviderMessageChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;

import java.util.List;

/**
 * 本地消息一级通道，统一注册并选择本地次级发送器。
 *
 * @author hk
 * @date 2026-07-29 16:00:00
 */
public class LocalMessageChannel extends AbstractProviderMessageChannel<LocalMessageSender> {

    /**
     * 创建本地消息一级通道。
     *
     * @param senders       本地消息次级发送器列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public LocalMessageChannel(List<LocalMessageSender> senders,
                               IMessageOutboxService outboxGateway) {
        super(MessageChannelType.LOCAL, senders, outboxGateway);
    }
}



