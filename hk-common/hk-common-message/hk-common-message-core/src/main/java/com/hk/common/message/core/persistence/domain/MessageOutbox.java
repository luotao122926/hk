package com.hk.common.message.core.persistence.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 消息发件箱持久化实体。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_message_outbox")
public class MessageOutbox extends BaseEntity {

    /**
     * 发件箱主键。
     */
    @TableId(value = "outbox_id", type = IdType.AUTO)
    private Long outboxId;

    /**
     * 物理投递标识。
     */
    private String deliveryId;

    /**
     * 消息标识。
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
     * 消息分组。
     */
    private String messageGroup;

    /**
     * 消息通道。
     */
    private String channel;

    /**
     * 次级发送类型。
     */
    private String sendType;

    /**
     * 消费模式。
     */
    private String consumeMode;

    /**
     * 是否需要消费。
     */
    private Boolean consumeRequired;

    /**
     * 消费状态。
     */
    private String consumeStatus;

    /**
     * 消费错误信息。
     */
    private String consumeErrorMessage;

    /**
     * 消费完成时间。
     */
    private LocalDateTime consumedTime;

    /**
     * JSON 内容。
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
     * 重试次数。
     */
    private Integer retryCount;

    /**
     * 最后错误信息。
     */
    private String errorMessage;
}
