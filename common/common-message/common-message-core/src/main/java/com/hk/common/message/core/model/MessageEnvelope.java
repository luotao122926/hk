package com.hk.common.message.core.model;

import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.enums.MessageConsumeMode;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

/**
 * 通道统一消息信封。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Getter
@Builder(toBuilder = true)
@Jacksonized
public class MessageEnvelope {

    /**
     * 消息消费模式。
     */
    @Builder.Default
    private final MessageConsumeMode consumeMode = MessageConsumeMode.NORMAL;

    /**
     * 当前物理投递唯一标识。
     */
    private final String deliveryId;

    /**
     * 消息唯一标识。
     */
    private final String messageId;

    /**
     * 业务消息类型。
     */
    private final String businessType;

    /**
     * 消息主题。
     */
    private final String topic;

    /**
     * MQ 消息分组标识。
     */
    private final String group;

    /**
     * JSON 格式的消息内容。
     */
    private final String payloadJson;

    /**
     * 已渲染的消息正文。
     */
    private final String content;

    /**
     * 已渲染的消息标题。
     */
    private final String title;

    /**
     * 消息接收人。
     */
    private final List<String> receivers;

    /**
     * 当前发送通道。
     */
    private final MessageChannelType channel;

    /**
     * 具体消息发送类型。
     */
    private final String sendType;

    /**
     * 当前投递是否需要业务消费。
     */
    private final boolean consumeRequired;

    /**
     * 链路标识。
     */
    private final String traceId;
}
