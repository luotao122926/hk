package com.hk.message.core.model;

import lombok.Builder;
import lombok.Getter;

/**
 * 数据库消息模板定义。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Getter
@Builder
public class MessageTemplate {
    /**
     * 模板编码。
     */
    private final String code;

    /**
     * 模板通道。
     */
    private final String channel;

    /**
     * 邮件标题或短信标题。
     */
    private final String title;

    /**
     * 模板正文。
     */
    private final String content;

    /**
     * 模板版本。
     */
    private final Integer version;
}
