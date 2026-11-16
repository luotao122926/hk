package com.hk.common.message.channel.thirdparty;

/**
 * 第三方消息发送异常。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
public class ThirdPartyMessageException extends RuntimeException {
    /**
     * 创建第三方消息异常。
     *
     * @param message 异常信息
     */
    public ThirdPartyMessageException(String message) {
        super(message);
    }

    /**
     * 创建带原始异常的第三方消息异常。
     *
     * @param message 异常信息
     * @param cause   原始异常
     */
    public ThirdPartyMessageException(String message, Throwable cause) {
        super(message, cause);
    }
}
