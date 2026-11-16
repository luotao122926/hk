package com.hk.common.message.core.model;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

/**
 * 消息运行上下文。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Getter
@Builder
public class MessageContext {

    /**
     * 当前用户标识。
     */
    private final String userId;

    /**
     * 当前租户标识。
     */
    private final String tenantId;

    /**
     * 当前链路标识。
     */
    private final String traceId;

    /**
     * 其他上下文属性。
     */
    private final Map<String, Object> attributes;
}
