package com.hk.common.message.core.model;

import com.hk.common.message.core.enums.MessageConsumeMode;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * 消息发送命令。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Getter
@Setter
@Builder
public class MessageCommand {

    /**
     * 消息消费模式。
     */
    @Builder.Default
    private MessageConsumeMode consumeMode = MessageConsumeMode.NORMAL;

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
     * 消息标题，未配置模板时作为最终标题使用。
     */
    private String title;

    /**
     * 消息正文，未配置模板时作为最终正文使用。
     */
    private String content;

    /**
     * MQ 消息分组标识。
     */
    private String group;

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
     * 消息物理投递目标列表。
     */
    private List<MessageTarget> targets;

}
