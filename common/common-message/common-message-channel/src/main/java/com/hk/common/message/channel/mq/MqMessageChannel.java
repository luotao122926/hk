package com.hk.common.message.channel.mq;

import com.hk.common.message.channel.support.AbstractProviderMessageChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;

import java.util.List;

/**
 * MQ 一级消息通道，统一处理 MQ 校验、单次发送和次级客户端选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class MqMessageChannel extends AbstractProviderMessageChannel<MessageMqClient> {

    /**
     * 创建 MQ 一级消息通道。
     *
     * @param clients       MQ 次级客户端列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public MqMessageChannel(List<MessageMqClient> clients, IMessageOutboxService outboxGateway) {
        super(MessageChannelType.MQ, clients, outboxGateway);
    }

    /**
     * 在具体 MQ 客户端发送前校验 MQ 公共参数。
     *
     * @param sender   已选择的 MQ 次级客户端
     * @param envelope 消息信封
     */
    @Override
    protected void beforeProviderSend(MessageMqClient sender, MessageEnvelope envelope) {
        if (envelope.getTopic() == null || envelope.getTopic().isBlank()) {
            throw new IllegalArgumentException("MQ 消息主题不能为空");
        }
    }

}



