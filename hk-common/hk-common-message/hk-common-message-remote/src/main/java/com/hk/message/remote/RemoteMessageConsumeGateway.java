package com.hk.message.remote;

import com.hk.message.core.enums.MessageConsumeClaim;
import com.hk.message.core.gateway.MessageConsumeGateway;
import com.hk.message.core.model.MessageEnvelope;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.dto.MessageConsumeDTO;
import org.springframework.stereotype.Component;

/**
 * 通过系统服务保存消息消费记录。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Component
public class RemoteMessageConsumeGateway implements MessageConsumeGateway {
    /**
     * 消息远程服务。
     */
    private final RemoteMessageService remoteMessageService;

    /**
     * 创建远程消费记录网关。
     *
     * @param remoteMessageService 消息远程服务
     */
    public RemoteMessageConsumeGateway(RemoteMessageService remoteMessageService) {
        this.remoteMessageService = remoteMessageService;
    }

    /**
     * 原子领取物理投递的消费处理权。
     *
     * @param envelope 消息信封
     * @return 消费领取结果
     */
    @Override
    public MessageConsumeClaim claim(MessageEnvelope envelope) {
        String result = RemoteMessageResponseValidator.requireData(
                remoteMessageService.claimConsume(envelope.getDeliveryId()), "领取消息消费权");
        if (result == null || result.isBlank()) {
            throw new IllegalStateException("System 服务未返回消息消费领取结果");
        }
        return MessageConsumeClaim.valueOf(result);
    }

    /**
     * 判断消息是否已经成功消费。
     *
     * @param messageId    消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    @Override
    public boolean consumed(String messageId, String consumerCode) {
        Boolean result = RemoteMessageResponseValidator.requireData(
                remoteMessageService.consumed(messageId, consumerCode), "查询消息消费状态");
        return Boolean.TRUE.equals(result);
    }

    /**
     * 保存消费结果。
     *
     * @param envelope     消息信封
     * @param consumerCode 消费者标识
     * @param success      是否成功
     * @param errorMessage 错误信息
     */
    @Override
    public void record(
            MessageEnvelope envelope,
            String consumerCode,
            boolean success,
            String errorMessage) {
        MessageConsumeDTO dto = new MessageConsumeDTO();
        dto.setMessageId(envelope.getMessageId());
        dto.setConsumerCode(consumerCode);
        dto.setStatus(success ? "1" : "2");
        dto.setErrorMessage(errorMessage);
        RemoteMessageResponseValidator.requireTrue(
                remoteMessageService.saveConsume(dto), "保存消息消费记录");
    }

    /**
     * 标记物理投递消费成功。
     *
     * @param deliveryId 物理投递标识
     */
    @Override
    public void markSuccess(String deliveryId) {
        markStatus(deliveryId, "SUCCESS", null);
    }

    /**
     * 标记物理投递消费失败。
     *
     * @param deliveryId   物理投递标识
     * @param errorMessage 失败原因
     */
    @Override
    public void markFailure(String deliveryId, String errorMessage) {
        markStatus(deliveryId, "FAILED", errorMessage);
    }

    /**
     * 标记物理投递不需要消费。
     *
     * @param deliveryId 物理投递标识
     */
    @Override
    public void markNotRequired(String deliveryId) {
        markStatus(deliveryId, "NOT_REQUIRED", null);
    }

    /**
     * 标记物理投递属于重复消费。
     *
     * @param deliveryId 物理投递标识
     */
    @Override
    public void markDuplicate(String deliveryId) {
        markStatus(deliveryId, "DUPLICATE", null);
    }

    /**
     * 调用 System 服务更新物理投递消费状态。
     *
     * @param deliveryId   物理投递标识
     * @param status       消费状态
     * @param errorMessage 消费失败原因
     */
    private void markStatus(String deliveryId, String status, String errorMessage) {
        RemoteMessageResponseValidator.requireTrue(
                remoteMessageService.markConsumeStatus(deliveryId, status, errorMessage),
                "更新消息消费状态");
    }
}
