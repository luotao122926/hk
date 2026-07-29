package com.hk.message.core.model;

import com.hk.message.core.enums.MessageChannelType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * 消息发送命令。
 *
 * @author hk
 * @date 2026-07-28 13:09:32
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
     * 需要逐一发送的通道列表。
     */
    private MessageChannelType[] channels;

    /**
     * 具体消息发送类型。
     */
    private String sendType;

    /**
     * 最大重试次数。
     */
    private int maxRetries;

    /**
     * 是否允许发送失败后自动重试，默认不允许。
     */
    private boolean allowRetry;
}
