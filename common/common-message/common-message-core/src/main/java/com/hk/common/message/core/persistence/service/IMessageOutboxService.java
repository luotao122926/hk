package com.hk.common.message.core.persistence.service;

import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.domain.MessageOutbox;
import com.hk.common.message.core.persistence.model.MessageOutboxQuery;

import java.util.List;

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
     * 保存发件箱实体。
     *
     * @param outbox 发件箱实体
     * @return 是否保存成功
     */
    boolean saveEntity(MessageOutbox outbox);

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

    /**
     * 查询发件箱列表。
     *
     * @param query 查询条件
     * @return 发件箱列表
     */
    List<MessageOutbox> list(MessageOutboxQuery query);

    /**
     * 查询指定发件箱记录。
     *
     * @param outboxId 发件箱主键
     * @return 发件箱实体
     */
    MessageOutbox findById(Long outboxId);

    /**
     * 按投递标识查询发件箱记录。
     *
     * @param deliveryId 物理投递标识
     * @return 发件箱实体
     */
    MessageOutbox findByDeliveryId(String deliveryId);

    /**
     * 更新消费状态。
     *
     * @param deliveryId   物理投递标识
     * @param status       消费状态
     * @param errorMessage 消费错误信息
     * @return 是否更新成功
     */
    boolean updateConsumeStatus(String deliveryId, String status, String errorMessage);

    /**
     * 原子领取失败消息。
     *
     * @param outboxId 发件箱主键
     * @return 是否领取成功
     */
    boolean claimFailure(Long outboxId);
}


