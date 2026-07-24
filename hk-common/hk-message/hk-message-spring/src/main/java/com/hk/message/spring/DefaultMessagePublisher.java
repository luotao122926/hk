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
import java.util.List;
import java.util.Map;

/**
 * 默认消息发布器。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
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
        channelProvider.orderedStream().forEach(channel -> channels.put(channel.getType(), channel));
        this.templateGateway = templateGateway.getIfAvailable();
        this.outboxGateway = outboxGateway.getIfAvailable();
        this.templateRenderer = templateRenderer;
    }

    /**
     * 发布消息。
     *
     * @param command 消息命令
     */
    @Override
    public void publish(MessageCommand command) {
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
                    .content(content)
                    .title(title)
                    .receivers(command.getReceivers())
                    .channel(channelType)
                    .sendType(command.getSendType())
                    .traceId(null)
                    .build();
            if (outboxGateway != null) {
                outboxGateway.save(envelope, command.getMaxRetries());
            }
            if (!dispatch(channelType, envelope)) {
                continue;
            }
            if (command.getMode() != com.hk.message.core.enums.MessageSendMode.ALL) {
                return;
            }
        }
    }

    /**
     * 重发已有消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void resend(MessageEnvelope envelope) {
        dispatch(envelope.getChannel(), envelope);
    }

    /**
     * 发送消息到指定通道。
     *
     * @param channelType 消息通道类型
     * @param envelope 消息信封
     * @return 是否已成功提交到通道
     */
    private boolean dispatch(MessageChannelType channelType, MessageEnvelope envelope) {
        MessageChannel channel = channels.get(channelType);
        if (channel == null) {
            if (outboxGateway != null) {
                outboxGateway.markFailure(envelope.getMessageId(), channelType, "未找到消息通道", null);
            }
            return false;
        }
        try {
            channel.send(envelope);
            return true;
        } catch (Exception exception) {
            if (outboxGateway != null) {
                outboxGateway.markFailure(envelope.getMessageId(), channelType, exception.getMessage(), null);
            }
            return false;
        }
    }

    /**
     * 判断当前通道是否已经注册。
     *
     * @param channelType 消息通道
     * @return 是否存在通道
     */
    public boolean hasChannel(MessageChannelType channelType) {
        return channels.containsKey(channelType);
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
