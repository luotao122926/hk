package com.hk.message.core.enums;

/**
 * 多通道发送模式。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public enum MessageSendMode {
    /**
     * 所有通道都发送。
     */
    ALL,
    /**
     * 按通道顺序发送，任一通道成功后结束。
     */
    FIRST_SUCCESS,
    /**
     * 按通道顺序发送，失败后切换备用通道。
     */
    FALLBACK
}
