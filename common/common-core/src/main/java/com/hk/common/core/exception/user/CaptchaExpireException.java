package com.hk.common.core.exception.user;

/**
 * 验证码失效异常类
 *
 * @author hk
 */
public class CaptchaExpireException extends UserException {
    public CaptchaExpireException() {
        super("user.jcaptcha.expire", null);
    }
}
