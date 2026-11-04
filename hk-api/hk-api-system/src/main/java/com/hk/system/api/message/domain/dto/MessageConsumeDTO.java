package com.hk.system.api.message.domain.dto;

import lombok.Data;

/**
 * 消息消费记录远程数据对象。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Data
public class MessageConsumeDTO {

    /**
     * 消息唯一标识。
     */
    private String messageId;

    /**
     * 消费者标识。
     */
    private String consumerCode;

    /**
     * 消费状态。
     */
    private String status;

    /**
     * 错误信息。
     */
    private String errorMessage;
}
