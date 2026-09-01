package com.hk.message.core.persistence.service;

import com.hk.message.core.persistence.IMessageOutboxService;
import com.hk.message.core.model.MessageEnvelope;
import com.hk.message.core.enums.MessageConsumeMode;
import com.hk.message.core.persistence.domain.MessageOutbox;
import com.hk.message.core.persistence.mapper.MessageOutboxMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import static com.hk.message.core.constant.MessageCoreConstants.*;

/**
 * 本地消息发件箱网关，直接访问当前服务数据库。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Component
public class MessageOutboxServiceImpl implements IMessageOutboxService {

    @Resource
    private MessageOutboxMapper mapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(MessageEnvelope envelope) {
        MessageOutbox row = new MessageOutbox();
        row.setDeliveryId(envelope.getDeliveryId());
        row.setMessageId(envelope.getMessageId());
        row.setBusinessType(envelope.getBusinessType());
        row.setTopic(envelope.getTopic());
        row.setMessageGroup(envelope.getGroup());
        row.setChannel(envelope.getChannel().name());
        row.setSendType(envelope.getSendType());
        row.setConsumeMode(envelope.getConsumeMode() == null ? MessageConsumeMode.NORMAL.name() : envelope.getConsumeMode().name());
        row.setConsumeRequired(envelope.isConsumeRequired());
        row.setConsumeStatus(envelope.isConsumeRequired() ? CONSUME_STATUS_PENDING : CONSUME_STATUS_NOT_REQUIRED);
        row.setPayloadJson(envelope.getPayloadJson());
        row.setContent(envelope.getContent());
        row.setTitle(envelope.getTitle());
        mapper.insert(row);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markSending(String deliveryId) {
        update(deliveryId, SEND_STATUS_SENDING, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markSuccess(String deliveryId) {
        update(deliveryId, SEND_STATUS_SUCCESS, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markFailure(String deliveryId, String errorMessage) {
        update(deliveryId, SEND_STATUS_FAILED, errorMessage);
    }

    private void update(String deliveryId, String status, String errorMessage) {
        mapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .set(MessageOutbox::getStatus, status)
                .set(MessageOutbox::getErrorMessage, errorMessage));
    }
}




