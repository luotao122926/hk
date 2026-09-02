package com.hk.common.message.core.model;

import com.hk.common.message.core.enums.MessageChannelType;

/**
 * 单个消息物理投递目标。
 *
 * @param channel         一级消息通道
 * @param sendType        次级发送类型
 * @param consumeRequired 是否需要业务消费
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public record MessageTarget(
        MessageChannelType channel,
        String sendType,
        boolean consumeRequired) {
}
