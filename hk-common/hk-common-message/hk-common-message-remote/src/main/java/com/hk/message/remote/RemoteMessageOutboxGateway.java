package com.hk.message.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.enums.MessageConsumeMode;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.dto.MessageOutboxDTO;
import org.springframework.stereotype.Component;

/**
 * 通过系统服务保存消息发件箱。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Component
public class RemoteMessageOutboxGateway implements MessageOutboxGateway {
    /**
     * 消息远程服务。
     */
    private final RemoteMessageService remoteMessageService;

    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建远程发件箱网关。
     *
     * @param remoteMessageService 消息远程服务
     * @param objectMapper         JSON 序列化器
     */
    public RemoteMessageOutboxGateway(RemoteMessageService remoteMessageService, ObjectMapper objectMapper) {
        this.remoteMessageService = remoteMessageService;
        this.objectMapper = objectMapper;
    }

    /**
     * 保存发件箱记录。
     *
     * @param envelope 消息信封
     */
    @Override
    public void save(MessageEnvelope envelope) {
        try {
            MessageOutboxDTO dto = new MessageOutboxDTO();
            dto.setDeliveryId(envelope.getDeliveryId());
            dto.setMessageId(envelope.getMessageId());
            dto.setBusinessType(envelope.getBusinessType());
            dto.setTopic(envelope.getTopic());
            dto.setMessageGroup(envelope.getGroup());
            dto.setChannel(envelope.getChannel().name());
            dto.setSendType(envelope.getSendType());
            dto.setConsumeMode(envelope.getConsumeMode() == null
                    ? MessageConsumeMode.NORMAL.name() : envelope.getConsumeMode().name());
            dto.setConsumeRequired(envelope.isConsumeRequired());
            dto.setPayloadJson(envelope.getPayloadJson());
            dto.setContent(envelope.getContent());
            dto.setTitle(envelope.getTitle());
            dto.setReceiversJson(objectMapper.writeValueAsString(envelope.getReceivers()));
            RemoteMessageResponseValidator.requireTrue(
                    remoteMessageService.saveOutbox(dto), "保存消息发件箱");
        } catch (Exception exception) {
            throw new IllegalStateException("保存消息发件箱失败", exception);
        }
    }

    /**
     * 标记消息正在发送。
     *
     * @param deliveryId 物理投递标识
     */
    @Override
    public void markSending(String deliveryId) {
        RemoteMessageResponseValidator.requireTrue(
                remoteMessageService.markOutboxSending(deliveryId), "标记消息发送中");
    }

    /**
     * 标记消息发送成功。
     *
     * @param deliveryId 物理投递标识
     */
    @Override
    public void markSuccess(String deliveryId) {
        RemoteMessageResponseValidator.requireTrue(
                remoteMessageService.markOutboxSuccess(deliveryId), "标记消息发送成功");
    }

    /**
     * 标记消息发送失败。
     *
     * @param deliveryId   物理投递标识
     * @param errorMessage 错误信息
     */
    @Override
    public void markFailure(String deliveryId, String errorMessage) {
        RemoteMessageResponseValidator.requireTrue(
                remoteMessageService.markOutboxFailure(
                        deliveryId,
                        errorMessage == null ? "" : errorMessage),
                "标记消息发送失败");
    }
}
