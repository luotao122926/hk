package com.hk.message.core.persistence.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.message.core.enums.MessageConsumeClaim;
import com.hk.message.core.persistence.IMessageConsumeService;
import com.hk.message.core.model.MessageEnvelope;
import com.hk.message.core.persistence.domain.MessageOutbox;
import com.hk.message.core.persistence.mapper.MessageConsumeMapper;
import com.hk.message.core.persistence.mapper.MessageOutboxMapper;
import com.hk.message.core.persistence.domain.MessageConsume;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import static com.hk.message.core.constant.MessageCoreConstants.*;

/**
 * 本地消息消费网关，直接访问当前服务数据库。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Component
public class MessageConsumeServiceImpl implements IMessageConsumeService {

    @Resource
    private MessageOutboxMapper outboxMapper;
    @Resource
    private MessageConsumeMapper consumeMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public MessageConsumeClaim claim(MessageEnvelope envelope) {
        MessageOutbox row = outboxMapper.selectOne(new LambdaQueryWrapper<MessageOutbox>().eq(MessageOutbox::getDeliveryId, envelope.getDeliveryId()));
        if (row == null) return MessageConsumeClaim.DUPLICATE;
        if (!Boolean.TRUE.equals(row.getConsumeRequired())) return MessageConsumeClaim.NOT_REQUIRED;
        int count = outboxMapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, envelope.getDeliveryId()).eq(MessageOutbox::getConsumeStatus, CONSUME_STATUS_PENDING)
                .set(MessageOutbox::getConsumeStatus, CONSUME_STATUS_PROCESSING));
        return count > 0 ? MessageConsumeClaim.ACQUIRED : MessageConsumeClaim.DUPLICATE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean consumed(String messageId, String consumerCode) {
        return consumeMapper.selectCount(new LambdaQueryWrapper<MessageConsume>()
                .eq(MessageConsume::getMessageId, messageId).eq(MessageConsume::getConsumerCode, consumerCode)
                .eq(MessageConsume::getStatus, CONSUME_RECORD_SUCCESS)) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void record(MessageEnvelope envelope, String consumerCode, boolean success, String errorMessage) {
        MessageConsume c = new MessageConsume();
        c.setMessageId(envelope.getMessageId());
        c.setConsumerCode(consumerCode);
        c.setStatus(success ? CONSUME_RECORD_SUCCESS : CONSUME_RECORD_FAILED);
        c.setErrorMessage(errorMessage);
        MessageConsume old = consumeMapper.selectOne(new LambdaQueryWrapper<MessageConsume>()
                .eq(MessageConsume::getMessageId, c.getMessageId()).eq(MessageConsume::getConsumerCode, c.getConsumerCode()));
        if (old == null) consumeMapper.insert(c); else { old.setStatus(c.getStatus()); old.setErrorMessage(c.getErrorMessage()); consumeMapper.updateById(old); }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markSuccess(String deliveryId) {
        update(deliveryId, CONSUME_STATUS_SUCCESS, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markFailure(String deliveryId, String errorMessage) {
        update(deliveryId, CONSUME_STATUS_FAILED, errorMessage);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markNotRequired(String deliveryId) {
        update(deliveryId, CONSUME_STATUS_NOT_REQUIRED, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markDuplicate(String deliveryId) {
        update(deliveryId, CONSUME_STATUS_DUPLICATE, null);
    }

    private void update(String deliveryId, String status, String errorMessage) {
        outboxMapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId).set(MessageOutbox::getConsumeStatus, status)
                .set(MessageOutbox::getConsumeErrorMessage, errorMessage));
    }
}

