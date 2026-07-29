package com.hk.message.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.SysMessageOutboxDTO;
import org.springframework.stereotype.Component;

/**
 * 通过系统服务保存消息发件箱。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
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
     * @param objectMapper JSON 序列化器
     */
    public RemoteMessageOutboxGateway(RemoteMessageService remoteMessageService, ObjectMapper objectMapper) {
        this.remoteMessageService = remoteMessageService;
        this.objectMapper = objectMapper;
    }

    /**
     * 保存发件箱记录。
     *
     * @param envelope 消息信封
     * @param maxRetries 最大重试次数
     */
    @Override
    public void save(MessageEnvelope envelope, int maxRetries) {
        try {
            SysMessageOutboxDTO dto = new SysMessageOutboxDTO();
            dto.setMessageId(envelope.getMessageId());
            dto.setBusinessType(envelope.getBusinessType());
            dto.setTopic(envelope.getTopic());
            dto.setChannel(envelope.getChannel().name());
            dto.setPayloadJson(envelope.getPayloadJson());
            dto.setContent(envelope.getContent());
            dto.setTitle(envelope.getTitle());
            dto.setReceiversJson(objectMapper.writeValueAsString(envelope.getReceivers()));
            dto.setMaxRetries(maxRetries);
            dto.setAllowRetry(envelope.isAllowRetry());
            remoteMessageService.saveOutbox(dto);
        } catch (Exception exception) {
            throw new IllegalStateException("保存消息发件箱失败", exception);
        }
    }

    /**
     * 标记消息发送成功。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     */
    @Override
    public void markSuccess(String messageId, MessageChannelType channel) {
        remoteMessageService.markOutboxSuccess(messageId, channel.name());
    }

    /**
     * 标记消息发送失败。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     * @param errorMessage 错误信息
     */
    @Override
    public void markFailure(
            String messageId,
            MessageChannelType channel,
            String errorMessage,
            java.time.LocalDateTime nextRetryTime) {
        remoteMessageService.markOutboxFailure(
                messageId,
                channel.name(),
                errorMessage == null ? "" : errorMessage,
                nextRetryTime == null ? null : nextRetryTime.toString());
    }
}
