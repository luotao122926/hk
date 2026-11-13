package com.hk.common.message.spring.publisher;

import com.hk.common.core.trace.TraceContext;

import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.common.message.core.model.MessageContext;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.model.MessageTarget;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import com.hk.common.message.core.persistence.service.IMessageTemplateService;
import com.hk.common.message.core.persistence.domain.MessageTemplate;
import com.hk.common.message.core.template.MessageTemplateRenderer;
import org.springframework.beans.factory.ObjectProvider;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

import static com.hk.common.message.core.constant.MessageCoreConstants.DEFAULT_MQ_GROUP;

/**
 * 消息总通道，统一注册一级通道并执行消息构建、持久化和路由模板。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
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
    private final IMessageTemplateService templateGateway;

    /**
     * 发件箱访问网关。
     */
    private final IMessageOutboxService outboxGateway;

    /**
     * 模板渲染器。
     */
    private final MessageTemplateRenderer templateRenderer;

    /**
     * 创建默认消息发布器。
     *
     * @param objectMapper     JSON 序列化器
     * @param channelProvider  消息通道提供器
     * @param templateGateway  模板网关
     * @param outboxGateway    发件箱网关
     * @param templateRenderer 模板渲染器
     */
    public DefaultMessagePublisher(
            ObjectMapper objectMapper,
            ObjectProvider<MessageChannel> channelProvider,
            ObjectProvider<IMessageTemplateService> templateGateway,
            ObjectProvider<IMessageOutboxService> outboxGateway,
            MessageTemplateRenderer templateRenderer) {
        this.objectMapper = objectMapper;
        channelProvider.orderedStream().forEach(this::registerChannel);
        this.templateGateway = templateGateway.getIfAvailable();
        this.outboxGateway = outboxGateway.getIfAvailable();
        this.templateRenderer = templateRenderer;
    }

    /**
     * 将逻辑消息拆分并发布到全部物理投递目标。
     *
     * @param command 消息命令
     */
    @Override
    public final void publish(MessageCommand command) {
        validateCommand(command);
        try (TraceContext.Scope ignored = TraceContext.open(TraceContext.resolve(TraceContext.current()))) {
            String payloadJson = writeJson(command.getPayload());
            RuntimeException firstFailure = null;
            for (MessageTarget target : command.getTargets()) {
                MessageEnvelope envelope = createEnvelope(command, target, payloadJson);
                try {
                    if (outboxGateway != null) {
                        outboxGateway.save(envelope);
                    }
                    dispatch(target.channel(), envelope);
                } catch (RuntimeException exception) {
                    if (firstFailure == null) {
                        firstFailure = exception;
                    }
                }
            }
            if (firstFailure != null) {
                throw firstFailure;
            }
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
        try (TraceContext.Scope ignored = TraceContext.open(TraceContext.resolve(envelope.getTraceId()))) {
            dispatch(envelope.getChannel(), envelope);
        }
    }

    /**
     * 发送消息到指定通道。
     *
     * @param channelType 消息通道类型
     * @param envelope    消息信封
     */
    private void dispatch(MessageChannelType channelType, MessageEnvelope envelope) {
        MessageChannel channel = channels.get(channelType);
        if (channel == null) {
            if (outboxGateway != null) {
                outboxGateway.markFailure(envelope.getDeliveryId(), "未找到消息通道");
            }
            throw new IllegalStateException("未注册一级消息通道: " + channelType);
        }
        channel.send(envelope);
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
        if (command.getTargets() == null || command.getTargets().isEmpty()) {
            throw new IllegalArgumentException("消息投递目标不能为空");
        }
        Set<String> targetKeys = new HashSet<>();
        for (MessageTarget target : command.getTargets()) {
            if (target == null || target.channel() == null) {
                throw new IllegalArgumentException("消息投递目标及其一级通道不能为空");
            }
            String sendType = target.sendType() == null
                    ? "" : target.sendType().trim().toLowerCase(Locale.ROOT);
            if (!targetKeys.add(target.channel().name() + ":" + sendType)) {
                throw new IllegalArgumentException("消息投递目标重复: " + target.channel() + ":" + sendType);
            }
        }
    }

    /**
     * 为单个物理投递目标创建独立消息信封。
     *
     * @param command     逻辑消息命令
     * @param target      物理投递目标
     * @param payloadJson 已序列化业务数据
     * @return 独立消息信封
     */
    private MessageEnvelope createEnvelope(MessageCommand command,
                                           MessageTarget target,
                                           String payloadJson) {
        MessageTemplate template = findTemplate(command, target.channel());
        String traceId = TraceContext.current();
        MessageContext context = MessageContext.builder().traceId(traceId).build();
        MessageTemplate rendered = templateRenderer.render(template, command.getPayload(), context);
        return MessageEnvelope.builder()
                .deliveryId(UUID.randomUUID().toString())
                .messageId(command.getMessageId())
                .consumeMode(command.getConsumeMode())
                .businessType(command.getBusinessType())
                .topic(command.getTopic())
                .group(resolveGroup(command, target))
                .payloadJson(payloadJson)
                .content(rendered == null ? resolveContent(command, payloadJson) : rendered.getContent())
                .title(rendered == null ? command.getTitle() : rendered.getTitle())
                .receivers(command.getReceivers() == null ? List.of() : command.getReceivers())
                .channel(target.channel())
                .sendType(target.sendType())
                .consumeRequired(target.consumeRequired())
                .traceId(traceId)
                .build();
    }

    /**
     * 解析未配置模板时的消息正文。
     *
     * @param command     消息发送命令
     * @param payloadJson 序列化后的业务数据
     * @return 消息正文
     */
    private String resolveContent(MessageCommand command, String payloadJson) {
        return command.getContent() == null ? payloadJson : command.getContent();
    }

    /**
     * 解析消息分组，MQ 消息未指定分组时使用默认值。
     *
     * @param command 消息命令
     * @param target  物理投递目标
     * @return 消息分组
     */
    private String resolveGroup(MessageCommand command, MessageTarget target) {
        if (target.channel() != MessageChannelType.MQ) {
            return command.getGroup();
        }
        return command.getGroup() == null || command.getGroup().isBlank()
                ? DEFAULT_MQ_GROUP : command.getGroup().trim();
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

