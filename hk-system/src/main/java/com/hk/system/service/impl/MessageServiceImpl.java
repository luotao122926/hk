package com.hk.system.service.impl;

import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.enums.MessageConsumeMode;
import com.hk.common.message.core.enums.MessageSendStatus;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.IMessageConsumeService;
import com.hk.common.message.core.persistence.IMessageOutboxService;
import com.hk.common.message.core.persistence.IMessageTemplateService;
import com.hk.common.message.core.persistence.domain.MessageOutbox;
import com.hk.common.message.core.persistence.domain.MessageTemplate;
import com.hk.common.message.core.persistence.mapper.MessageTemplateMapper;
import com.hk.common.message.core.persistence.model.MessageOutboxQuery;
import com.hk.system.api.domain.dto.MessageConsumeDTO;
import com.hk.system.api.domain.dto.MessageOutboxDTO;
import com.hk.system.api.domain.vo.MessageTemplateVO;
import com.hk.system.domain.dto.MessageOutboxQueryDTO;
import com.hk.system.service.IMessageService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

import static com.hk.common.message.core.constant.MessageCoreConstants.CONSUME_STATUS_NOT_TRACKED;
import static com.hk.common.message.core.constant.MessageCoreConstants.CONSUME_STATUS_SUCCESS;

/**
 * 消息数据管理服务实现。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Service
public class MessageServiceImpl extends BatchServiceImpl<MessageTemplateMapper, MessageTemplate>
        implements IMessageService {
    /**
     * 模板数据访问接口。
     */
    @Resource
    private IMessageTemplateService templateService;

    /**
     * 发件箱数据访问接口。
     */
    @Resource
    private IMessageOutboxService outboxService;

    /**
     * 消息消费记录公共服务。
     */
    @Resource
    private IMessageConsumeService consumeService;

    /**
     * 消息发布器。
     */
    @Resource
    private MessagePublisher messagePublisher;

    /**
     * JSON 转换器。
     */
    @Resource
    private ObjectMapper objectMapper;

    /**
     * 查询启用模板。
     *
     * @param templateCode 模板编码
     * @param channel      消息通道
     * @return 模板数据
     */
    @Override
    public MessageTemplateVO findTemplate(String templateCode, String channel) {
        MessageTemplate entity = templateService.findEnabled(templateCode,
                MessageChannelType.valueOf(channel));
        if (entity == null) {
            return null;
        }
        MessageTemplateVO dto = new MessageTemplateVO();
        dto.setTemplateCode(entity.getTemplateCode());
        dto.setChannel(entity.getChannel());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setVersion(entity.getVersion());
        return dto;
    }

    /**
     * 保存发件箱记录。
     *
     * @param outbox 发件箱数据
     * @return 保存结果
     */
    @Override
    public boolean saveOutbox(MessageOutboxDTO outbox) {
        MessageOutbox entity = new MessageOutbox();
        BeanUtils.copyProperties(outbox, entity);
        if (StringUtils.isBlank(entity.getDeliveryId())) {
            entity.setDeliveryId(UUID.randomUUID().toString());
        }
        entity.setStatus(MessageSendStatus.PENDING.getCode());
        entity.setRetryCount(0);
        entity.setConsumeMode(resolveConsumeMode(outbox.getConsumeMode()).name());
        entity.setConsumeRequired(Boolean.TRUE.equals(outbox.getConsumeRequired()));
        entity.setConsumeStatus(resolveConsumeStatus(entity));
        return outboxService.saveEntity(entity);
    }

    /**
     * 标记发件箱消息正在发送。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @Override
    public boolean markOutboxSending(String deliveryId) {
        outboxService.markSending(deliveryId);
        return true;
    }

    /**
     * 查询发件箱列表。
     *
     * @param query 查询条件
     * @return 发件箱实体列表
     */
    @Override
    public List<MessageOutbox> selectOutboxList(MessageOutboxQueryDTO query) {
        MessageOutboxQuery commonQuery = new MessageOutboxQuery();
        if (query != null) {
            commonQuery.setMessageId(query.getMessageId());
            commonQuery.setBusinessType(query.getBusinessType());
            commonQuery.setTopic(query.getTopic());
            commonQuery.setChannel(query.getChannel());
            commonQuery.setStatus(query.getStatus());
        }
        return outboxService.list(commonQuery);
    }

    /**
     * 标记发件箱消息发送成功。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @Override
    public boolean markOutboxSuccess(String deliveryId) {
        outboxService.markSuccess(deliveryId);
        return true;
    }

    /**
     * 标记发件箱消息发送失败。
     *
     * @param deliveryId   物理投递标识
     * @param errorMessage 错误信息
     * @return 处理结果
     */
    @Override
    public boolean markOutboxFailure(String deliveryId, String errorMessage) {
        outboxService.markFailure(deliveryId, trimErrorMessage(errorMessage));
        return true;
    }

    /**
     * 原子领取物理投递的消费处理权。
     *
     * @param deliveryId 物理投递标识
     * @return 消费领取结果编码
     */
    @Override
    public String claimConsume(String deliveryId) {
        MessageOutbox outbox = outboxService.findByDeliveryId(deliveryId);
        if (outbox == null) {
            return "DUPLICATE";
        }
        if (!Boolean.TRUE.equals(outbox.getConsumeRequired())) {
            return "NOT_REQUIRED";
        }
        return outboxService.updateConsumeStatus(deliveryId, "PROCESSING", null) ? "ACQUIRED" : "DUPLICATE";
    }

    /**
     * 更新物理投递的消费状态。
     *
     * @param deliveryId   物理投递标识
     * @param status       消费状态
     * @param errorMessage 消费失败原因
     * @return 处理结果
     */
    @Override
    public boolean markConsumeStatus(String deliveryId, String status, String errorMessage) {
        Set<String> supportedStatuses = Set.of("NOT_REQUIRED", "SUCCESS", "FAILED", "DUPLICATE");
        if (!supportedStatuses.contains(status)) {
            throw new IllegalArgumentException("不支持的消息消费状态: " + status);
        }
        return outboxService.updateConsumeStatus(deliveryId, status,
                "FAILED".equals(status) ? trimErrorMessage(errorMessage) : null);
    }

    /**
     * 原子领取失败的发件箱消息并执行一次重发。
     *
     * @param outboxId 发件箱主键
     * @return 处理结果
     */
    @Override
    public boolean resendOutbox(Long outboxId) {
        MessageOutbox outbox = outboxService.findById(outboxId);
        if (outbox == null) {
            return false;
        }
        if (CONSUME_STATUS_SUCCESS.equalsIgnoreCase(outbox.getConsumeStatus())
                || "1".equals(outbox.getConsumeStatus())) {
            return false;
        }
        if (!outboxService.claimFailure(outboxId)) {
            return false;
        }
        try {
            messagePublisher.resend(toEnvelope(outbox));
            return true;
        } catch (RuntimeException exception) {
            markOutboxFailure(outbox.getDeliveryId(), exception.getMessage());
            return false;
        }
    }

    /**
     * 保存消费记录。
     *
     * @param consume 消费记录
     * @return 保存结果
     */
    @Override
    public boolean saveConsume(MessageConsumeDTO consume) {
        boolean success = "1".equals(consume.getStatus())
                || "SUCCESS".equalsIgnoreCase(consume.getStatus());
        return consumeService.save(consume.getMessageId(), consume.getConsumerCode(), success,
                trimErrorMessage(consume.getErrorMessage()));
    }

    /**
     * 判断消息是否已经消费成功。
     *
     * @param messageId    消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    @Override
    public boolean consumed(String messageId, String consumerCode) {
        return consumeService.consumed(messageId, consumerCode);
    }


    /**
     * 截断超过数据库字段长度的消息错误信息。
     *
     * @param errorMessage 原始错误信息
     * @return 截断后的错误信息
     */
    private String trimErrorMessage(String errorMessage) {
        if (errorMessage == null) {
            return null;
        }
        return errorMessage.length() > 2000 ? errorMessage.substring(0, 2000) : errorMessage;
    }

    /**
     * 将发件箱实体转换为消息信封。
     *
     * @param outbox 发件箱实体
     * @return 消息信封
     */
    private MessageEnvelope toEnvelope(MessageOutbox outbox) {
        List<String> receivers = new ArrayList<>();
        if (StringUtils.isNotBlank(outbox.getReceiversJson())) {
            try {
                receivers = objectMapper.readValue(outbox.getReceiversJson(), new TypeReference<List<String>>() {
                });
            } catch (Exception exception) {
                throw new IllegalStateException("解析消息接收人失败", exception);
            }
        }
        return MessageEnvelope.builder()
                .deliveryId(outbox.getDeliveryId())
                .messageId(outbox.getMessageId())
                .businessType(outbox.getBusinessType())
                .topic(outbox.getTopic())
                .group(outbox.getMessageGroup())
                .payloadJson(outbox.getPayloadJson())
                .content(outbox.getContent())
                .title(outbox.getTitle())
                .receivers(receivers)
                .channel(MessageChannelType.valueOf(outbox.getChannel()))
                .sendType(outbox.getSendType())
                .consumeMode(resolveConsumeMode(outbox.getConsumeMode()))
                .consumeRequired(Boolean.TRUE.equals(outbox.getConsumeRequired()))
                .traceId(null)
                .build();
    }

    /**
     * 解析持久化的消费模式，并将历史空值兼容为普通消费。
     *
     * @param consumeMode 持久化消费模式
     * @return 消息消费模式
     */
    private MessageConsumeMode resolveConsumeMode(String consumeMode) {
        if (StringUtils.isBlank(consumeMode)) {
            return MessageConsumeMode.NORMAL;
        }
        try {
            return MessageConsumeMode.valueOf(consumeMode.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("不支持的消息消费模式: " + consumeMode, exception);
        }
    }

    /**
     * 根据消费模式和消费开关确定发件箱初始消费状态。
     *
     * @param outbox 发件箱实体
     * @return 初始消费状态
     */
    private String resolveConsumeStatus(MessageOutbox outbox) {
        if (resolveConsumeMode(outbox.getConsumeMode()) == MessageConsumeMode.BROADCAST) {
            return CONSUME_STATUS_NOT_TRACKED;
        }
        return Boolean.TRUE.equals(outbox.getConsumeRequired()) ? "PENDING" : "NOT_REQUIRED";
    }
}
