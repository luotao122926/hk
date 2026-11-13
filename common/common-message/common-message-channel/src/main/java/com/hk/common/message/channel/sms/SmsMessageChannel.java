package com.hk.common.message.channel.sms;

import com.hk.common.message.channel.support.AbstractProviderMessageChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;

import java.util.List;

/**
 * 短信一级消息通道，统一处理接收人校验、单次发送和短信客户端选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class SmsMessageChannel extends AbstractProviderMessageChannel<MessageSmsClient> {

    /**
     * 创建短信一级消息通道。
     *
     * @param clients       短信次级客户端列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public SmsMessageChannel(List<MessageSmsClient> clients, IMessageOutboxService outboxGateway) {
        super(MessageChannelType.SMS, clients, outboxGateway);
    }

    /**
     * 在具体短信客户端发送前校验短信公共参数。
     *
     * @param sender   已选择的短信次级客户端
     * @param envelope 消息信封
     */
    @Override
    protected void beforeProviderSend(MessageSmsClient sender, MessageEnvelope envelope) {
        if (envelope.getReceivers() == null || envelope.getReceivers().isEmpty()) {
            throw new IllegalArgumentException("短信接收人不能为空");
        }
    }

}



