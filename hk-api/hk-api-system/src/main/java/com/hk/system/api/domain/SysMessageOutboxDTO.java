package com.hk.system.api.domain;

import lombok.Data;

/**
 * 消息发件箱远程数据对象。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Data
public class SysMessageOutboxDTO {
    /**
     * 发件箱主键。
     */
    private Long outboxId;

    /**
     * 消息唯一标识。
     */
    private String messageId;

    /**
     * 业务类型。
     */
    private String businessType;

    /**
     * 消息主题。
     */
    private String topic;

    /**
     * 消息通道。
     */
    private String channel;

    /**
     * JSON 消息内容。
     */
    private String payloadJson;

    /**
     * 消息正文。
     */
    private String content;

    /**
     * 消息标题。
     */
    private String title;

    /**
     * 接收人 JSON。
     */
    private String receiversJson;

    /**
     * 最大重试次数。
     */
    private Integer maxRetries;

    /**
     * 是否允许发送失败后自动重试。
     */
    private Boolean allowRetry;

    /**
     * 已重试次数。
     */
    private Integer retryCount;

    /**
     * 发送状态。
     */
    private String status;

    /**
     * 错误信息。
     */
    private String errorMessage;
}
