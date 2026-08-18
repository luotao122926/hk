package com.hk.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.message.core.enums.MessageConsumeMode;
import com.hk.message.core.enums.MessageSendStatus;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.model.MessageEnvelope;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.system.api.domain.MessageConsumeDTO;
import com.hk.system.api.domain.MessageOutboxDTO;
import com.hk.system.api.domain.vo.MessageTemplateVO;
import com.hk.system.domain.MessageConsume;
import com.hk.system.domain.MessageOutbox;
import com.hk.system.domain.MessageTemplate;
import com.hk.system.domain.dto.MessageOutboxQueryDTO;
import com.hk.system.mapper.MessageConsumeMapper;
import com.hk.system.mapper.MessageOutboxMapper;
import com.hk.system.mapper.MessageTemplateMapper;
import com.hk.system.service.IMessageService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import static com.hk.message.core.constant.MessageCoreConstants.CONSUME_STATUS_NOT_TRACKED;

/**
 * 消息数据管理服务实现。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageTemplateMapper, MessageTemplate>
        implements IMessageService {
    /**
     * 模板数据访问接口。
     */
    @Resource
    private MessageTemplateMapper templateMapper;

    /**
     * 发件箱数据访问接口。
     */
    @Resource
    private MessageOutboxMapper outboxMapper;

    /**
     * 消费记录数据访问接口。
     */
    @Resource
    private MessageConsumeMapper consumeMapper;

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
     * @param channel 消息通道
     * @return 模板数据
     */
    @Override
    public MessageTemplateVO findTemplate(String templateCode, String channel) {
        MessageTemplate entity = templateMapper.selectList(new LambdaQueryWrapper<MessageTemplate>()
                .eq(MessageTemplate::getTemplateCode, templateCode)
                .eq(MessageTemplate::getChannel, channel)
                .eq(MessageTemplate::getStatus, "0")
                .orderByDesc(MessageTemplate::getVersion))
                .stream()
                .findFirst()
                .orElse(null);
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
        return outboxMapper.insert(entity) > 0;
    }

    /**
     * 标记发件箱消息正在发送。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @Override
    public boolean markOutboxSending(String deliveryId) {
        return outboxMapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .set(MessageOutbox::getStatus, MessageSendStatus.SENDING.getCode())
                .set(MessageOutbox::getErrorMessage, null)) > 0;
    }

    /**
     * 查询发件箱列表。
     *
     * @param query 查询条件
     * @return 发件箱实体列表
     */
    @Override
    public List<MessageOutbox> selectOutboxList(MessageOutboxQueryDTO query) {
        return outboxMapper.selectList(buildOutboxQuery(query)
                .orderByDesc(MessageOutbox::getCreateTime)
                .orderByDesc(MessageOutbox::getOutboxId));
    }

    /**
     * 标记发件箱消息发送成功。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @Override
    public boolean markOutboxSuccess(String deliveryId) {
        return outboxMapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .set(MessageOutbox::getStatus, MessageSendStatus.SUCCESS.getCode())
                .set(MessageOutbox::getErrorMessage, null)) > 0;
    }

    /**
     * 标记发件箱消息发送失败。
     *
     * @param deliveryId 物理投递标识
     * @param errorMessage 错误信息
     * @return 处理结果
     */
    @Override
    public boolean markOutboxFailure(String deliveryId, String errorMessage) {
        return outboxMapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .set(MessageOutbox::getStatus, MessageSendStatus.FAILED.getCode())
                .set(MessageOutbox::getErrorMessage, trimErrorMessage(errorMessage))) > 0;
    }

    /**
     * 原子领取物理投递的消费处理权。
     *
     * @param deliveryId 物理投递标识
     * @return 消费领取结果编码
     */
    @Override
    public String claimConsume(String deliveryId) {
        MessageOutbox outbox = outboxMapper.selectOne(new LambdaQueryWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId));
        if (outbox == null) {
            return "DUPLICATE";
        }
        if (!Boolean.TRUE.equals(outbox.getConsumeRequired())) {
            return "NOT_REQUIRED";
        }
        int updated = outboxMapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .eq(MessageOutbox::getConsumeStatus, "PENDING")
                .set(MessageOutbox::getConsumeStatus, "PROCESSING")
                .set(MessageOutbox::getConsumeErrorMessage, null));
        return updated > 0 ? "ACQUIRED" : "DUPLICATE";
    }

    /**
     * 更新物理投递的消费状态。
     *
     * @param deliveryId 物理投递标识
     * @param status 消费状态
     * @param errorMessage 消费失败原因
     * @return 处理结果
     */
    @Override
    public boolean markConsumeStatus(String deliveryId, String status, String errorMessage) {
        Set<String> supportedStatuses = Set.of("NOT_REQUIRED", "SUCCESS", "FAILED", "DUPLICATE");
        if (!supportedStatuses.contains(status)) {
            throw new IllegalArgumentException("不支持的消息消费状态: " + status);
        }
        return outboxMapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getDeliveryId, deliveryId)
                .set(MessageOutbox::getConsumeStatus, status)
                .set(MessageOutbox::getConsumeErrorMessage,
                        "FAILED".equals(status) ? trimErrorMessage(errorMessage) : null)
                .set(MessageOutbox::getConsumedTime, LocalDateTime.now())) > 0;
    }

    /**
     * 原子领取失败的发件箱消息并执行一次重发。
     *
     * @param outboxId 发件箱主键
     * @return 处理结果
     */
    @Override
    public boolean resendOutbox(Long outboxId) {
        MessageOutbox outbox = outboxMapper.selectById(outboxId);
        if (outbox == null) {
            return false;
        }
        int claimed = outboxMapper.update(null, new LambdaUpdateWrapper<MessageOutbox>()
                .eq(MessageOutbox::getOutboxId, outboxId)
                .eq(MessageOutbox::getStatus, MessageSendStatus.FAILED.getCode())
                .set(MessageOutbox::getStatus, MessageSendStatus.SENDING.getCode())
                .set(MessageOutbox::getErrorMessage, null)
                .setSql("retry_count = COALESCE(retry_count, 0) + 1"));
        if (claimed == 0) {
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
        MessageConsume existing = consumeMapper.selectOne(new LambdaQueryWrapper<MessageConsume>()
                .eq(MessageConsume::getMessageId, consume.getMessageId())
                .eq(MessageConsume::getConsumerCode, consume.getConsumerCode()));
        if (existing != null) {
            existing.setStatus(consume.getStatus());
            existing.setErrorMessage(trimErrorMessage(consume.getErrorMessage()));
            return consumeMapper.updateById(existing) > 0;
        }
        MessageConsume entity = new MessageConsume();
        BeanUtils.copyProperties(consume, entity);
        entity.setErrorMessage(trimErrorMessage(entity.getErrorMessage()));
        return consumeMapper.insert(entity) > 0;
    }

    /**
     * 判断消息是否已经消费成功。
     *
     * @param messageId 消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    @Override
    public boolean consumed(String messageId, String consumerCode) {
        return consumeMapper.selectCount(new LambdaQueryWrapper<MessageConsume>()
                .eq(MessageConsume::getMessageId, messageId)
                .eq(MessageConsume::getConsumerCode, consumerCode)
                .eq(MessageConsume::getStatus, "1")) > 0;
    }

    /**
     * 构建发件箱查询条件。
     *
     * @param query 查询请求
     * @return 查询条件
     */
    private LambdaQueryWrapper<MessageOutbox> buildOutboxQuery(MessageOutboxQueryDTO query) {
        MessageOutboxQueryDTO safeQuery = query == null ? new MessageOutboxQueryDTO() : query;
        return new LambdaQueryWrapper<MessageOutbox>()
                .like(StringUtils.isNotBlank(safeQuery.getMessageId()), MessageOutbox::getMessageId,
                        safeQuery.getMessageId())
                .like(StringUtils.isNotBlank(safeQuery.getBusinessType()), MessageOutbox::getBusinessType,
                        safeQuery.getBusinessType())
                .like(StringUtils.isNotBlank(safeQuery.getTopic()), MessageOutbox::getTopic, safeQuery.getTopic())
                .eq(StringUtils.isNotBlank(safeQuery.getChannel()), MessageOutbox::getChannel,
                        safeQuery.getChannel())
                .eq(StringUtils.isNotBlank(safeQuery.getStatus()), MessageOutbox::getStatus,
                        safeQuery.getStatus());
    }

    /**
     * 截断超过数据库字段长度的消息错误信息。
     *
     * @param retryCount 已重试次数
     * @return 等待秒数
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
                .channel(com.hk.message.core.enums.MessageChannelType.valueOf(outbox.getChannel()))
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
