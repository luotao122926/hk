package com.hk.system.message.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 消息发件箱返回对象。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Getter
@Setter
public class MessageOutboxVO extends BaseVO {

    /**
     * 发件箱主键。
     */
    private Long id;

    /**
     * 物理投递唯一标识。
     */
    private String deliveryId;

    /**
     * 消息唯一标识。
     */
    private String messageId;

    /**
     * 消息链路追踪标识。
     */
    private String traceId;

    /**
     * 业务类型。
     */
    private String businessType;

    /**
     * 消息主题。
     */
    private String topic;

    /**
     * MQ 消息分组标识。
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
     * 消息消费模式。
     */
    private String consumeMode;

    /**
     * 是否需要业务消费。
     */
    private Boolean consumeRequired;

    /**
     * 消费状态。
     */
    private String consumeStatus;

    /**
     * 消费失败原因。
     */
    private String consumeErrorMessage;

    /**
     * 消费完成时间。
     */
    private LocalDateTime consumedTime;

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
     * 最后一次错误信息。
     */
    private String errorMessage;
}
