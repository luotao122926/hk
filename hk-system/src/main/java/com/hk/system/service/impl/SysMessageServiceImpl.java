package com.hk.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.model.MessageEnvelope;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.system.api.domain.SysMessageConsumeDTO;
import com.hk.system.api.domain.SysMessageOutboxDTO;
import com.hk.system.api.domain.vo.SysMessageTemplateVO;
import com.hk.system.domain.SysMessageConsume;
import com.hk.system.domain.SysMessageOutbox;
import com.hk.system.domain.SysMessageTemplate;
import com.hk.system.domain.dto.SysMessageOutboxQueryDTO;
import com.hk.system.mapper.SysMessageConsumeMapper;
import com.hk.system.mapper.SysMessageOutboxMapper;
import com.hk.system.mapper.SysMessageTemplateMapper;
import com.hk.system.service.ISysMessageService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息数据管理服务实现。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Service
public class SysMessageServiceImpl extends ServiceImpl<SysMessageTemplateMapper, SysMessageTemplate>
        implements ISysMessageService {
    /**
     * 模板数据访问接口。
     */
    @Resource
    private SysMessageTemplateMapper templateMapper;

    /**
     * 发件箱数据访问接口。
     */
    @Resource
    private SysMessageOutboxMapper outboxMapper;

    /**
     * 消费记录数据访问接口。
     */
    @Resource
    private SysMessageConsumeMapper consumeMapper;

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
    public SysMessageTemplateVO findTemplate(String templateCode, String channel) {
        SysMessageTemplate entity = templateMapper.selectOne(new LambdaQueryWrapper<SysMessageTemplate>()
                .eq(SysMessageTemplate::getTemplateCode, templateCode)
                .eq(SysMessageTemplate::getChannel, channel)
                .eq(SysMessageTemplate::getStatus, "0")
                .orderByDesc(SysMessageTemplate::getVersion)
                .last("limit 1"));
        if (entity == null) {
            return null;
        }
        SysMessageTemplateVO dto = new SysMessageTemplateVO();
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
    public boolean saveOutbox(SysMessageOutboxDTO outbox) {
        SysMessageOutbox entity = new SysMessageOutbox();
        BeanUtils.copyProperties(outbox, entity);
        entity.setStatus("0");
        entity.setRetryCount(0);
        entity.setAllowRetry(Boolean.TRUE.equals(outbox.getAllowRetry()));
        entity.setMaxRetries(Boolean.TRUE.equals(entity.getAllowRetry()) ? entity.getMaxRetries() : 0);
        entity.setNextRetryTime(LocalDateTime.now());
        return outboxMapper.insert(entity) > 0;
    }

    /**
     * 查询发件箱列表。
     *
     * @param query 查询条件
     * @return 发件箱实体列表
     */
    @Override
    public List<SysMessageOutbox> selectOutboxList(SysMessageOutboxQueryDTO query) {
        return outboxMapper.selectList(buildOutboxQuery(query)
                .orderByDesc(SysMessageOutbox::getCreateTime)
                .orderByDesc(SysMessageOutbox::getOutboxId));
    }

    /**
     * 标记发件箱消息发送成功。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     * @return 处理结果
     */
    @Override
    public boolean markOutboxSuccess(String messageId, String channel) {
        return outboxMapper.update(null, new LambdaUpdateWrapper<SysMessageOutbox>()
                .eq(SysMessageOutbox::getMessageId, messageId)
                .eq(SysMessageOutbox::getChannel, channel)
                .set(SysMessageOutbox::getStatus, "1")
                .set(SysMessageOutbox::getNextRetryTime, null)
                .set(SysMessageOutbox::getErrorMessage, null)) > 0;
    }

    /**
     * 标记发件箱消息发送失败。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     * @param errorMessage 错误信息
     * @return 处理结果
     */
    @Override
    public boolean markOutboxFailure(
            String messageId,
            String channel,
            String errorMessage,
            LocalDateTime nextRetryTime) {
        SysMessageOutbox outbox = outboxMapper.selectOne(new LambdaQueryWrapper<SysMessageOutbox>()
                .eq(SysMessageOutbox::getMessageId, messageId)
                .eq(SysMessageOutbox::getChannel, channel)
                .last("limit 1"));
        if (outbox == null) {
            return false;
        }
        int retryCount = outbox.getRetryCount() == null ? 0 : outbox.getRetryCount();
        int maxRetries = Boolean.TRUE.equals(outbox.getAllowRetry())
                ? (outbox.getMaxRetries() == null ? 3 : outbox.getMaxRetries())
                : 0;
        int nextRetryCount = retryCount + 1;
        outbox.setRetryCount(nextRetryCount);
        outbox.setStatus(nextRetryTime == null || nextRetryCount > maxRetries ? "2" : "0");
        outbox.setNextRetryTime(nextRetryTime);
        outbox.setErrorMessage(trimErrorMessage(errorMessage));
        return outboxMapper.updateById(outbox) > 0;
    }

    /**
     * 将发件箱消息重新放入待发送队列。
     *
     * @param outboxId 发件箱主键
     * @return 处理结果
     */
    @Override
    public boolean resendOutbox(Long outboxId) {
        SysMessageOutbox outbox = outboxMapper.selectById(outboxId);
        if (outbox == null) {
            return false;
        }
        outbox.setStatus("0");
        outbox.setRetryCount(0);
        outbox.setNextRetryTime(LocalDateTime.now());
        outbox.setErrorMessage(null);
        boolean updated = outboxMapper.updateById(outbox) > 0;
        if (!updated) {
            return false;
        }
        messagePublisher.resend(toEnvelope(outbox));
        return true;
    }

    /**
     * 保存消费记录。
     *
     * @param consume 消费记录
     * @return 保存结果
     */
    @Override
    public boolean saveConsume(SysMessageConsumeDTO consume) {
        SysMessageConsume entity = new SysMessageConsume();
        BeanUtils.copyProperties(consume, entity);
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
        return consumeMapper.selectCount(new LambdaQueryWrapper<SysMessageConsume>()
                .eq(SysMessageConsume::getMessageId, messageId)
                .eq(SysMessageConsume::getConsumerCode, consumerCode)
                .eq(SysMessageConsume::getStatus, "1")) > 0;
    }

    /**
     * 构建发件箱查询条件。
     *
     * @param query 查询请求
     * @return 查询条件
     */
    private LambdaQueryWrapper<SysMessageOutbox> buildOutboxQuery(SysMessageOutboxQueryDTO query) {
        SysMessageOutboxQueryDTO safeQuery = query == null ? new SysMessageOutboxQueryDTO() : query;
        return new LambdaQueryWrapper<SysMessageOutbox>()
                .like(StringUtils.isNotBlank(safeQuery.getMessageId()), SysMessageOutbox::getMessageId,
                        safeQuery.getMessageId())
                .like(StringUtils.isNotBlank(safeQuery.getBusinessType()), SysMessageOutbox::getBusinessType,
                        safeQuery.getBusinessType())
                .like(StringUtils.isNotBlank(safeQuery.getTopic()), SysMessageOutbox::getTopic, safeQuery.getTopic())
                .eq(StringUtils.isNotBlank(safeQuery.getChannel()), SysMessageOutbox::getChannel,
                        safeQuery.getChannel())
                .eq(StringUtils.isNotBlank(safeQuery.getStatus()), SysMessageOutbox::getStatus,
                        safeQuery.getStatus());
    }

    /**
     * 计算下一次重试等待秒数。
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
    private MessageEnvelope toEnvelope(SysMessageOutbox outbox) {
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
                .messageId(outbox.getMessageId())
                .businessType(outbox.getBusinessType())
                .topic(outbox.getTopic())
                .payloadJson(outbox.getPayloadJson())
                .maxRetries(outbox.getMaxRetries())
                .allowRetry(Boolean.TRUE.equals(outbox.getAllowRetry()))
                .content(outbox.getContent())
                .title(outbox.getTitle())
                .receivers(receivers)
                .channel(com.hk.message.core.enums.MessageChannelType.valueOf(outbox.getChannel()))
                .traceId(null)
                .build();
    }
}
