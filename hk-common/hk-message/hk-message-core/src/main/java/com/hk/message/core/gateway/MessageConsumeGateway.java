package com.hk.message.core.gateway;

import com.hk.message.core.model.MessageEnvelope;

/**
 * 消费记录远程访问接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface MessageConsumeGateway {
    /**
     * 判断消息是否已经成功消费。
     *
     * @param messageId 消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    boolean consumed(String messageId, String consumerCode);

    /**
     * 保存消费结果。
     *
     * @param envelope 消息信封
     * @param consumerCode 消费者标识
     * @param success 是否成功
     * @param errorMessage 错误信息
     */
    void record(MessageEnvelope envelope, String consumerCode, boolean success, String errorMessage);
}
