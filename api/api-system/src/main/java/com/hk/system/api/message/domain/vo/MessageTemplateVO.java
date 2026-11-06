package com.hk.system.api.message.domain.vo;

import lombok.Data;

/**
 * 消息模板远程返回对象。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Data
public class MessageTemplateVO {

    /**
     * 模板编码。
     */
    private String templateCode;

    /**
     * 消息通道。
     */
    private String channel;

    /**
     * 模板标题。
     */
    private String title;

    /**
     * 模板正文。
     */
    private String content;

    /**
     * 模板版本。
     */
    private Integer version;
}
