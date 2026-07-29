package com.hk.message.core.model;

import lombok.Builder;
import lombok.Getter;

/**
 * 消息发件箱待发送记录。
 *
 * @author hk
 * @date 2026-07-24 18:30:00
 */
@Getter
@Builder
public class MessageOutboxRecord {
    /**
     * 消息信封。
     */
    private final MessageEnvelope envelope;

    /**
     * 已重试次数。
     */
    private final int retryCount;

    /**
     * 最大重试次数。
     */
    private final int maxRetries;

    /**
     * 是否允许发送失败后自动重试。
     */
    private final boolean allowRetry;
}
