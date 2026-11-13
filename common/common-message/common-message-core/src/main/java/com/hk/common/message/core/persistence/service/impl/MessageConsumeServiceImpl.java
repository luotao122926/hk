package com.hk.common.message.core.persistence.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.message.core.enums.MessageConsumeClaim;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.service.IMessageConsumeService;
import com.hk.common.message.core.persistence.domain.MessageConsume;
import com.hk.common.message.core.persistence.domain.MessageOutbox;
import com.hk.common.message.core.persistence.mapper.MessageConsumeMapper;
import com.hk.common.message.core.persistence.mapper.MessageOutboxMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static com.hk.common.message.core.constant.MessageCoreConstants.*;

/**
 * 本地消息消费网关，直接访问当前服务数据库。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Service
public class MessageConsumeServiceImpl extends BaseServiceImpl<MessageConsumeMapper, MessageConsume, Void>
        implements IMessageConsumeService {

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
        if (row == null) {
            return MessageConsumeClaim.DUPLICATE;
        }
        if (!Boolean.TRUE.equals(row.getConsumeRequired())) {
            return MessageConsumeClaim.NOT_REQUIRED;
        }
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
        save(envelope.getMessageId(), consumerCode, success, errorMessage);
    }

    /**
     * 保存或更新消息消费记录。
     *
     * @param messageId    消息标识
     * @param consumerCode 消费者标识
     * @param success      是否消费成功
     * @param errorMessage 消费错误信息
     */
    @Override
    public boolean save(String messageId, String consumerCode, boolean success, String errorMessage) {
        MessageConsume record = new MessageConsume();
        record.setMessageId(messageId);
        record.setConsumerCode(consumerCode);
        record.setStatus(success ? CONSUME_RECORD_SUCCESS : CONSUME_RECORD_FAILED);
        record.setErrorMessage(errorMessage);
        MessageConsume old = consumeMapper.selectOne(new LambdaQueryWrapper<MessageConsume>()
                .eq(MessageConsume::getMessageId, messageId)
                .eq(MessageConsume::getConsumerCode, consumerCode));
        if (old == null) {
            return consumeMapper.insert(record) > 0;
        } else {
            old.setStatus(record.getStatus());
            old.setErrorMessage(record.getErrorMessage());
            return consumeMapper.updateById(old) > 0;
        }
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
