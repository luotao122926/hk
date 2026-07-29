package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 消息发件箱返回对象。
 *
 * @author hk
 * @date 2026-07-24 18:30:00
 */
@Getter
@Setter
public class SysMessageOutboxVO extends BaseVO {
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
