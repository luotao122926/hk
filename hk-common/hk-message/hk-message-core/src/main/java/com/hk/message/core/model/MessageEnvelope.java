package com.hk.message.core.model;

import com.hk.message.core.enums.MessageChannelType;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

/**
 * 通道统一消息信封。
 *
 * @author hk
 * @date 2026-07-28 17:14:50
 */
@Getter
@Builder
@Jacksonized
public class MessageEnvelope {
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
     * JSON 格式的消息内容。
     */
    private final String payloadJson;

    /**
     * 最大重试次数。
     */
    private final Integer maxRetries;

    /**
     * 是否允许发送失败后自动重试。
     */
    private final boolean allowRetry;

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
     * 链路标识。
     */
    private final String traceId;
}
