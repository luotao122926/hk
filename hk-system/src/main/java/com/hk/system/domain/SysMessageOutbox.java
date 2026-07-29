package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 消息发件箱实体。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("sys_message_outbox")
public class SysMessageOutbox extends BaseEntity {
    /**
     * 发件箱主键。
     */
    @TableId(value = "outbox_id", type = IdType.AUTO)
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
     * 发送状态。
     */
    private String status;

    /**
     * 已重试次数。
     */
    private Integer retryCount;

    /**
     * 最大重试次数。
     */
    private Integer maxRetries;

    /**
     * 是否允许发送失败后自动重试。
     */
    private Boolean allowRetry;

    /**
     * 下次重试时间。
     */
    private LocalDateTime nextRetryTime;

    /**
     * 最后一次错误信息。
     */
    private String errorMessage;
}
