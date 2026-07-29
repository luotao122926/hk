package com.hk.message.channel.sms;

import com.hk.message.channel.support.AbstractProviderMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;

import java.util.List;

import static com.hk.message.channel.constant.MessageChannelConstants.MIN_SEND_RETRY_COUNT;
import static com.hk.message.channel.constant.MessageChannelConstants.SMS_RETRY_BASE_DELAY_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.SMS_RETRY_MAX_DELAY_MILLIS;

/**
 * 短信一级消息通道，统一处理接收人校验、重试和短信客户端选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class SmsMessageChannel extends AbstractProviderMessageChannel<MessageSmsClient> {

    /**
     * 创建短信一级消息通道。
     *
     * @param clients 短信次级客户端列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public SmsMessageChannel(List<MessageSmsClient> clients, MessageOutboxGateway outboxGateway) {
        super(MessageChannelType.SMS, clients, outboxGateway);
    }

    /**
     * 在具体短信客户端发送前校验短信公共参数。
     *
     * @param sender 已选择的短信次级客户端
     * @param envelope 消息信封
     */
    @Override
    protected void beforeProviderSend(MessageSmsClient sender, MessageEnvelope envelope) {
        if (envelope.getReceivers() == null || envelope.getReceivers().isEmpty()) {
            throw new IllegalArgumentException("短信接收人不能为空");
        }
    }

    /**
     * 计算短信通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(SMS_RETRY_MAX_DELAY_MILLIS,
                SMS_RETRY_BASE_DELAY_MILLIS * Math.max(MIN_SEND_RETRY_COUNT, retryCount));
    }
}
