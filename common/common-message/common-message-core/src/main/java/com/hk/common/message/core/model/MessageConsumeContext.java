package com.hk.common.message.core.model;

import lombok.Builder;
import lombok.Getter;

/**
 * 自定义消息消费者使用的统一消费上下文。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Getter
@Builder
public class MessageConsumeContext {

    /**
     * 当前物理投递标识。
     */
    private final String deliveryId;

    /**
     * 当前统一消息信封。
     */
    private final MessageEnvelope envelope;

    /**
     * 当前消费者编码。
     */
    private final String consumerCode;
}
