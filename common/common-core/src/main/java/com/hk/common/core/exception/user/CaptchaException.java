package com.hk.common.core.exception.user;

/**
 * 验证码错误异常类
 *
 * @author hk
 */
public class CaptchaException extends RuntimeException {
    public CaptchaException(String msg) {
        super(msg);
    }
}
