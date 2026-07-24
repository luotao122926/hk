package com.hk.message.core.model;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.enums.MessageSendMode;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * 消息发送命令。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Getter
@Setter
@Builder
public class MessageCommand {
    /**
     * 消息唯一标识。
     */
    private String messageId;

    /**
     * 业务消息类型。
     */
    private String businessType;

    /**
     * 消息主题。
     */
    private String topic;

    /**
     * 模板编码。
     */
    private String templateCode;

    /**
     * 未渲染的业务数据。
     */
    private Object payload;

    /**
     * 接收人列表。
     */
    private List<String> receivers;

    /**
     * 扩展属性。
     */
    private Map<String, Object> attributes;

    /**
     * 发送通道列表。
     */
    private MessageChannelType[] channels;

    /**
     * 具体消息发送类型。
     */
    private String sendType;

    /**
     * 多通道发送模式。
     */
    private MessageSendMode mode;

    /**
     * 最大重试次数。
     */
    private int maxRetries;
}
