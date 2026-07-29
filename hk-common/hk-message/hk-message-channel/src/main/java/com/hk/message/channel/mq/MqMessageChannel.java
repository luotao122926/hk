package com.hk.message.channel.mq;

import com.hk.message.channel.support.AbstractProviderMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;

import java.util.List;

import static com.hk.message.channel.constant.MessageChannelConstants.MIN_SEND_RETRY_COUNT;
import static com.hk.message.channel.constant.MessageChannelConstants.MQ_RETRY_BASE_DELAY_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.MQ_RETRY_MAX_DELAY_MILLIS;

/**
 * MQ 一级消息通道，统一处理 MQ 校验、重试和次级客户端选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class MqMessageChannel extends AbstractProviderMessageChannel<MessageMqClient> {

    /**
     * 创建 MQ 一级消息通道。
     *
     * @param clients MQ 次级客户端列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public MqMessageChannel(List<MessageMqClient> clients, MessageOutboxGateway outboxGateway) {
        super(MessageChannelType.MQ, clients, outboxGateway);
    }

    /**
     * 在具体 MQ 客户端发送前校验 MQ 公共参数。
     *
     * @param sender 已选择的 MQ 次级客户端
     * @param envelope 消息信封
     */
    @Override
    protected void beforeProviderSend(MessageMqClient sender, MessageEnvelope envelope) {
        if (envelope.getTopic() == null || envelope.getTopic().isBlank()) {
            throw new IllegalArgumentException("MQ 消息主题不能为空");
        }
    }

    /**
     * 计算 MQ 通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(MQ_RETRY_MAX_DELAY_MILLIS,
                MQ_RETRY_BASE_DELAY_MILLIS * Math.max(MIN_SEND_RETRY_COUNT, retryCount));
    }
}
