package com.hk.common.message.core.persistence.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.common.message.core.enums.MessageConsumeMode;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.IMessageOutboxService;
import com.hk.common.message.core.persistence.domain.MessageOutbox;
import com.hk.common.message.core.persistence.mapper.MessageOutboxMapper;
import com.hk.common.message.core.persistence.model.MessageOutboxQuery;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static com.hk.common.message.core.constant.MessageCoreConstants.*;

/**
 * 本地消息发件箱网关，直接访问当前服务数据库。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Service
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
     * 保存发件箱实体。
     *
     * @param outbox 发件箱实体
     * @return 是否保存成功
     */
    @Override
    public boolean saveEntity(MessageOutbox outbox) {
        return mapper.insert(outbox) > 0;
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

    /**
     * 查询发件箱列表。
     *
     * @param query 查询条件
     * @return 发件箱列表
     */
    @Override
    public java.util.List<MessageOutbox> list(MessageOutboxQuery query) {
        MessageOutboxQuery safe = query == null ? new MessageOutboxQuery() : query;
        return mapper.selectList(new LambdaQueryWrapper<MessageOutbox>()
                .like(safe.getMessageId() != null && !safe.getMessageId().isBlank(), MessageOutbox::getMessageId, safe.getMessageId())
                .like(safe.getBusinessType() != null && !safe.getBusinessType().isBlank(), MessageOutbox::getBusinessType, safe.getBusinessType())
                .like(safe.getTopic() != null && !safe.getTopic().isBlank(), MessageOutbox::getTopic, safe.getTopic())
                .eq(safe.getChannel() != null && !safe.getChannel().isBlank(), MessageOutbox::getChannel, safe.getChannel())
                .eq(safe.getStatus() != null && !safe.getStatus().isBlank(), MessageOutbox::getStatus, safe.getStatus())
                .orderByDesc(MessageOutbox::getCreateTime).orderByDesc(MessageOutbox::getOutboxId));
    }

    /**
     * 查询指定发件箱记录。
     *
     * @param outboxId 发件箱主键
     * @return 发件箱实体
     */
    @Override
    public MessageOutbox findById(Long outboxId) {
        return mapper.selectById(outboxId);
    }

    /**
     * 按投递标识查询发件箱记录。
     *
     * @param deliveryId 物理投递标识
     * @return 发件箱实体
     */
    @Override
    public MessageOutbox findByDeliveryId(String deliveryId) {
        return mapper.selectOne(new LambdaQueryWrapper<MessageOutbox>().eq(MessageOutbox::getDeliveryId, deliveryId));
    }

    /**
     * 更新消费状态。
     *
     * @param deliveryId   物理投递标识
     * @param status       消费状态
     * @param errorMessage 消费错误信息
     * @return 是否更新成功
     */
    @Override
    public boolean updateConsumeStatus(String deliveryId, String status, String errorMessage) {
        return mapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .set(MessageOutbox::getConsumeStatus, status)
                .set(MessageOutbox::getConsumeErrorMessage, errorMessage)) > 0;
    }

    /**
     * 原子领取失败消息。
     *
     * @param outboxId 发件箱主键
     * @return 是否领取成功
     */
    @Override
    public boolean claimFailure(Long outboxId) {
        return mapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getOutboxId, outboxId)
                .eq(MessageOutbox::getStatus, SEND_STATUS_FAILED)
                .set(MessageOutbox::getStatus, SEND_STATUS_SENDING)
                .set(MessageOutbox::getErrorMessage, null)
                .setSql("retry_count = COALESCE(retry_count, 0) + 1")) > 0;
    }

    /**
     * 更新发件箱发送状态和错误信息。
     *
     * @param deliveryId   物理投递标识
     * @param status       发送状态
     * @param errorMessage 错误信息
     */
    private void update(String deliveryId, String status, String errorMessage) {
        mapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .set(MessageOutbox::getStatus, status)
                .set(MessageOutbox::getErrorMessage, errorMessage));
    }
}

