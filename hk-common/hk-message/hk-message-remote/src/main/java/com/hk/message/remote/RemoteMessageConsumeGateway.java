package com.hk.message.remote;

import com.hk.message.core.gateway.MessageConsumeGateway;
import com.hk.message.core.model.MessageEnvelope;
import com.hk.system.api.RemoteMessageService;
import com.hk.system.api.domain.SysMessageConsumeDTO;
import org.springframework.stereotype.Component;

/**
 * 通过系统服务保存消息消费记录。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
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
     * 判断消息是否已经成功消费。
     *
     * @param messageId 消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    @Override
    public boolean consumed(String messageId, String consumerCode) {
        Boolean result = remoteMessageService.consumed(messageId, consumerCode).getData();
        return Boolean.TRUE.equals(result);
    }

    /**
     * 保存消费结果。
     *
     * @param envelope 消息信封
     * @param consumerCode 消费者标识
     * @param success 是否成功
     * @param errorMessage 错误信息
     */
    @Override
    public void record(
            MessageEnvelope envelope,
            String consumerCode,
            boolean success,
            String errorMessage) {
        SysMessageConsumeDTO dto = new SysMessageConsumeDTO();
        dto.setMessageId(envelope.getMessageId());
        dto.setConsumerCode(consumerCode);
        dto.setStatus(success ? "1" : "2");
        dto.setErrorMessage(errorMessage);
        remoteMessageService.saveConsume(dto);
    }
}
