package com.hk.message.core.gateway;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;

import java.time.LocalDateTime;

/**
 * 消息发件箱远程访问接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessageOutboxGateway {
    /**
     * 保存待发送消息。
     *
     * @param envelope 消息信封
     * @param maxRetries 最大重试次数
     */
    void save(MessageEnvelope envelope, int maxRetries);

    /**
     * 标记消息发送成功。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     */
    void markSuccess(String messageId, MessageChannelType channel);

    /**
     * 标记消息发送失败并计算下次重试时间。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     * @param errorMessage 错误信息
     * @param nextRetryTime 下次重试时间
     */
    void markFailure(
            String messageId,
            MessageChannelType channel,
            String errorMessage,
            LocalDateTime nextRetryTime);
}
