package com.hk.common.message.core.persistence.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.common.message.core.enums.MessageConsumeMode;
import com.hk.common.message.core.enums.MessageSendStatus;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.IMessageOutboxService;
import com.hk.common.message.core.persistence.domain.MessageOutbox;
import com.hk.common.message.core.persistence.mapper.MessageOutboxMapper;
import com.hk.common.message.core.persistence.model.MessageOutboxQuery;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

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

    @Resource
    private ObjectMapper objectMapper;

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
        row.setTitle(resolveTitle(envelope));
        row.setReceiversJson(writeReceivers(envelope.getReceivers()));
        row.setStatus(MessageSendStatus.PENDING.getCode());
        row.setRetryCount(0);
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
        if (outbox.getStatus() == null || outbox.getStatus().isBlank()) {
            outbox.setStatus(MessageSendStatus.PENDING.getCode());
        }
        if (outbox.getRetryCount() == null) {
            outbox.setRetryCount(0);
        }
        if (outbox.getTitle() == null || outbox.getTitle().isBlank()) {
            outbox.setTitle(resolveTitle(outbox));
        }
        return mapper.insert(outbox) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markSending(String deliveryId) {
        update(deliveryId, MessageSendStatus.SENDING.getCode(), null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markSuccess(String deliveryId) {
        update(deliveryId, MessageSendStatus.SUCCESS.getCode(), null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markFailure(String deliveryId, String errorMessage) {
        update(deliveryId, MessageSendStatus.FAILED.getCode(), errorMessage);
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
        LambdaUpdateWrapper<MessageOutbox> wrapper = new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .set(MessageOutbox::getConsumeStatus, status)
                .set(MessageOutbox::getConsumeErrorMessage, errorMessage);
        if (isTerminalConsumeStatus(status)) {
            wrapper.set(MessageOutbox::getConsumedTime, LocalDateTime.now());
        } else {
            wrapper.set(MessageOutbox::getConsumedTime, null);
        }
        return mapper.update(null, wrapper) > 0;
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
                .eq(MessageOutbox::getStatus, MessageSendStatus.FAILED.getCode())
                .set(MessageOutbox::getStatus, MessageSendStatus.SENDING.getCode())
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

    /**
     * 解析消息日志标题。
     *
     * @param envelope 消息信封
     * @return 消息标题
     */
    private String resolveTitle(MessageEnvelope envelope) {
        if (envelope.getTitle() != null && !envelope.getTitle().isBlank()) {
            return envelope.getTitle();
        }
        if (envelope.getBusinessType() != null && !envelope.getBusinessType().isBlank()) {
            return envelope.getBusinessType();
        }
        return envelope.getTopic();
    }

    /**
     * 解析持久化实体的消息日志标题。
     *
     * @param outbox 发件箱实体
     * @return 消息标题
     */
    private String resolveTitle(MessageOutbox outbox) {
        if (outbox.getBusinessType() != null && !outbox.getBusinessType().isBlank()) {
            return outbox.getBusinessType();
        }
        return outbox.getTopic();
    }

    /**
     * 将消息接收人序列化为可供失败重发恢复的 JSON。
     *
     * @param receivers 消息接收人
     * @return 接收人 JSON
     */
    private String writeReceivers(List<String> receivers) {
        try {
            return objectMapper.writeValueAsString(receivers == null ? List.of() : receivers);
        } catch (Exception exception) {
            throw new IllegalStateException("序列化消息接收人失败", exception);
        }
    }

    /**
     * 判断消费状态是否已经结束。
     *
     * @param status 消费状态
     * @return 是否为终态
     */
    private boolean isTerminalConsumeStatus(String status) {
        return CONSUME_STATUS_SUCCESS.equals(status)
                || CONSUME_STATUS_FAILED.equals(status)
                || CONSUME_STATUS_NOT_REQUIRED.equals(status)
                || CONSUME_STATUS_DUPLICATE.equals(status);
    }
}
