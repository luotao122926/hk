package com.hk.message.spring;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.channel.MessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.gateway.MessageTemplateGateway;
import com.hk.message.core.model.MessageCommand;
import com.hk.message.core.model.MessageContext;
import com.hk.message.core.model.MessageEnvelope;
import com.hk.message.core.model.MessageTemplate;
import com.hk.message.core.template.MessageTemplateRenderer;
import org.springframework.beans.factory.ObjectProvider;

import java.util.EnumMap;
import java.util.Map;

/**
 * 消息总通道，统一注册一级通道并执行消息构建、持久化和路由模板。
 *
 * @author hk
 * @date 2026-07-29 14:30:00
 */
public class DefaultMessagePublisher implements MessagePublisher {
    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 通道索引。
     */
    private final Map<MessageChannelType, MessageChannel> channels = new EnumMap<>(MessageChannelType.class);

    /**
     * 模板访问网关。
     */
    private final MessageTemplateGateway templateGateway;

    /**
     * 发件箱访问网关。
     */
    private final MessageOutboxGateway outboxGateway;

    /**
     * 模板渲染器。
     */
    private final MessageTemplateRenderer templateRenderer;

    /**
     * 创建默认消息发布器。
     *
     * @param objectMapper JSON 序列化器
     * @param channelProvider 消息通道提供器
     * @param templateGateway 模板网关
     * @param outboxGateway 发件箱网关
     * @param templateRenderer 模板渲染器
     */
    public DefaultMessagePublisher(
            ObjectMapper objectMapper,
            ObjectProvider<MessageChannel> channelProvider,
            ObjectProvider<MessageTemplateGateway> templateGateway,
            ObjectProvider<MessageOutboxGateway> outboxGateway,
            MessageTemplateRenderer templateRenderer) {
        this.objectMapper = objectMapper;
        channelProvider.orderedStream().forEach(this::registerChannel);
        this.templateGateway = templateGateway.getIfAvailable();
        this.outboxGateway = outboxGateway.getIfAvailable();
        this.templateRenderer = templateRenderer;
    }

    /**
     * 向命令声明的全部通道发布消息。
     *
     * @param command 消息命令
     */
    @Override
    public final void publish(MessageCommand command) {
        validateCommand(command);
        for (MessageChannelType channelType : command.getChannels()) {
            MessageTemplate template = findTemplate(command, channelType);
            MessageContext context = MessageContext.builder().traceId(null).build();
            MessageTemplate rendered = templateRenderer.render(template, command.getPayload(), context);
            String content = rendered == null ? writeJson(command.getPayload()) : rendered.getContent();
            String title = rendered == null ? null : rendered.getTitle();
            MessageEnvelope envelope = MessageEnvelope.builder()
                    .messageId(command.getMessageId())
                    .businessType(command.getBusinessType())
                    .topic(command.getTopic())
                    .payloadJson(writeJson(command.getPayload()))
                    .maxRetries(command.getMaxRetries())
                    .allowRetry(command.isAllowRetry())
                    .content(content)
                    .title(title)
                    .receivers(command.getReceivers())
                    .channel(channelType)
                    .sendType(command.getSendType())
                    .traceId(null)
                    .build();
            if (outboxGateway != null) {
                outboxGateway.save(envelope, resolveOutboxMaxRetries(channelType, command));
            }
            dispatch(channelType, envelope);
        }
    }

    /**
     * 重发已有消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public final void resend(MessageEnvelope envelope) {
        if (envelope == null || envelope.getChannel() == null) {
            throw new IllegalArgumentException("重发消息及其通道类型不能为空");
        }
        dispatch(envelope.getChannel(), envelope);
    }

    /**
     * 发送消息到指定通道。
     *
     * @param channelType 消息通道类型
     * @param envelope 消息信封
     */
    private void dispatch(MessageChannelType channelType, MessageEnvelope envelope) {
        MessageChannel channel = channels.get(channelType);
        if (channel == null) {
            if (outboxGateway != null) {
                outboxGateway.markFailure(envelope.getMessageId(), channelType, "未找到消息通道", null);
            }
            throw new IllegalStateException("未注册一级消息通道: " + channelType);
        }
        try {
            channel.send(envelope);
        } catch (Exception exception) {
            if (outboxGateway != null) {
                outboxGateway.markFailure(envelope.getMessageId(), channelType, exception.getMessage(), null);
            }
            throw exception;
        }
    }

    /**
     * 判断当前通道是否已经注册。
     *
     * @param channelType 消息通道
     * @return 是否存在通道
     */
    @Override
    public boolean hasChannel(MessageChannelType channelType) {
        return channels.containsKey(channelType);
    }

    /**
     * 计算发件箱保存的最大重试次数。
     *
     * @param channelType 消息通道类型
     * @param command 消息发送命令
     * @return 发件箱最大重试次数
     */
    private int resolveOutboxMaxRetries(MessageChannelType channelType, MessageCommand command) {
        if (channelType == MessageChannelType.LOCAL) {
            return 0;
        }
        return command.isAllowRetry() ? command.getMaxRetries() : 0;
    }

    /**
     * 注册一级消息通道并拒绝同类型重复实现。
     *
     * @param channel 一级消息通道
     */
    private void registerChannel(MessageChannel channel) {
        if (channel == null || channel.getType() == null) {
            throw new IllegalStateException("存在未声明类型的一级消息通道");
        }
        MessageChannel previous = channels.putIfAbsent(channel.getType(), channel);
        if (previous != null) {
            throw new IllegalStateException("一级消息通道重复注册: " + channel.getType());
        }
    }

    /**
     * 校验消息发送命令的公共字段。
     *
     * @param command 消息发送命令
     */
    private void validateCommand(MessageCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("消息发送命令不能为空");
        }
        if (command.getMessageId() == null || command.getMessageId().isBlank()) {
            throw new IllegalArgumentException("消息唯一标识不能为空");
        }
        if (command.getBusinessType() == null || command.getBusinessType().isBlank()) {
            throw new IllegalArgumentException("消息业务类型不能为空");
        }
        if (command.getChannels() == null || command.getChannels().length == 0) {
            throw new IllegalArgumentException("消息发送通道不能为空");
        }
    }

    /**
     * 查询当前通道模板。
     *
     * @param command 消息命令
     * @param channel 通道类型
     * @return 消息模板
     */
    private MessageTemplate findTemplate(MessageCommand command, MessageChannelType channel) {
        if (templateGateway == null || command.getTemplateCode() == null || command.getTemplateCode().isBlank()) {
            return null;
        }
        return templateGateway.findEnabled(command.getTemplateCode(), channel);
    }

    /**
     * 将对象序列化成 JSON。
     *
     * @param value 原始对象
     * @return JSON 字符串
     */
    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            throw new IllegalStateException("消息内容序列化失败", exception);
        }
    }
}
