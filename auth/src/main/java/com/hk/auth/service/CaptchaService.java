package com.hk.auth.service;

import com.hk.common.core.exception.user.CaptchaException;
import com.hk.common.core.web.domain.AjaxResult;

/**
 * 认证验证码服务。
 *
 * @author hk
 * @date 2026-08-26 11:00:00
 */
public interface CaptchaService {

    /**
     * 生成验证码并保存答案。
     *
     * @return 验证码图片和唯一标识
     * @throws CaptchaException 验证码配置或图片生成失败时抛出
     */
    AjaxResult<?> createCaptcha() throws CaptchaException;

    /**
     * 校验并消费验证码。
     *
     * @param code 用户提交的验证码
     * @param uuid 验证码唯一标识
     * @throws CaptchaException 验证码为空、失效或错误时抛出
     */
    void checkCaptcha(String code, String uuid) throws CaptchaException;
}
