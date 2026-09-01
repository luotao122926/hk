package com.hk.message.core.persistence;

import com.hk.message.core.model.MessageEnvelope;

/**
 * 消息发件箱远程访问接口。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public interface IMessageOutboxService {
    /**
     * 保存待发送消息。
     *
     * @param envelope 消息信封
     */
    void save(MessageEnvelope envelope);

    /**
     * 标记消息正在发送。
     *
     * @param deliveryId 物理投递标识
     */
    void markSending(String deliveryId);

    /**
     * 标记消息发送成功。
     *
     * @param deliveryId 物理投递标识
     */
    void markSuccess(String deliveryId);

    /**
     * 标记消息发送失败。
     *
     * @param deliveryId   物理投递标识
     * @param errorMessage 错误信息
     */
    void markFailure(String deliveryId, String errorMessage);
}


