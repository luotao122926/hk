package com.hk.common.message.core.persistence.service;

import com.hk.common.message.core.enums.MessageConsumeClaim;
import com.hk.common.message.core.model.MessageEnvelope;

/**
 * 消费记录远程访问接口。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public interface IMessageConsumeService {

    /**
     * 原子领取指定物理投递的消费处理权。
     *
     * @param envelope 消息信封
     * @return 消费领取结果
     */
    MessageConsumeClaim claim(MessageEnvelope envelope);

    /**
     * 判断消息是否已经成功消费。
     *
     * @param messageId    消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    boolean consumed(String messageId, String consumerCode);

    /**
     * 保存或更新消息消费记录。
     *
     * @param messageId    消息标识
     * @param consumerCode 消费者标识
     * @param success      是否消费成功
     * @param errorMessage 消费错误信息
     * @return 保存或更新是否成功
     */
    boolean save(String messageId, String consumerCode, boolean success, String errorMessage);

    /**
     * 保存消费结果。
     *
     * @param envelope     消息信封
     * @param consumerCode 消费者标识
     * @param success      是否成功
     * @param errorMessage 错误信息
     */
    void record(MessageEnvelope envelope, String consumerCode, boolean success, String errorMessage);

    /**
     * 标记物理投递消费成功。
     *
     * @param deliveryId 物理投递标识
     */
    void markSuccess(String deliveryId);

    /**
     * 标记物理投递消费失败。
     *
     * @param deliveryId   物理投递标识
     * @param errorMessage 失败原因
     */
    void markFailure(String deliveryId, String errorMessage);

    /**
     * 标记物理投递不需要消费。
     *
     * @param deliveryId 物理投递标识
     */
    void markNotRequired(String deliveryId);

    /**
     * 标记物理投递属于重复消费。
     *
     * @param deliveryId 物理投递标识
     */
    void markDuplicate(String deliveryId);
}


