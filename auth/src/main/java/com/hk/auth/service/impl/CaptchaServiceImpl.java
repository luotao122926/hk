package com.hk.auth.service.impl;

import com.google.code.kaptcha.Producer;
import com.hk.auth.config.properties.CaptchaProperties;
import com.hk.auth.service.CaptchaService;
import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.constant.Constants;
import com.hk.common.core.exception.user.CaptchaException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.codec.Base64;
import com.hk.common.core.utils.id.IdUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.redis.service.RedisService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.FastByteArrayOutputStream;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 的认证验证码服务实现。
 *
 * @author hk
 * @date 2026-08-26 11:00:00
 */
@Service
public class CaptchaServiceImpl implements CaptchaService {

    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    @Resource
    private RedisService redisService;

    @Resource
    private CaptchaProperties captchaProperties;

    /**
     * 生成验证码并将答案写入 Redis。
     *
     * @return 验证码图片和唯一标识
     */
    @Override
    public AjaxResult<?> createCaptcha() {
        AjaxResult<?> result = AjaxResult.success();
        boolean enabled = Boolean.TRUE.equals(captchaProperties.getEnabled());
        result.put("captchaEnabled", enabled);
        if (!enabled) {
            return result;
        }

        String uuid = IdUtils.simpleUUID();
        CaptchaContent content;
        if ("math".equalsIgnoreCase(captchaProperties.getType())) {
            String text = captchaProducerMath.createText();
            int separator = text.lastIndexOf('@');
            if (separator < 0) {
                throw new CaptchaException("数学验证码生成格式错误");
            }
            String expression = text.substring(0, separator);
            String answer = text.substring(separator + 1);
            content = new CaptchaContent(answer, captchaProducerMath.createImage(expression));
        } else if ("char".equalsIgnoreCase(captchaProperties.getType())) {
            String answer = captchaProducer.createText();
            content = new CaptchaContent(answer, captchaProducer.createImage(answer));
        } else {
            throw new CaptchaException("不支持的验证码类型：" + captchaProperties.getType());
        }
        redisService.setCacheObject(CacheConstants.CAPTCHA_CODE_KEY + uuid, content.answer(),
                Constants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        result.put("uuid", uuid);
        try (FastByteArrayOutputStream output = new FastByteArrayOutputStream()) {
            ImageIO.write(content.image(), "jpg", output);
            result.put("img", Base64.encode(output.toByteArray()));
        } catch (IOException exception) {
            throw new CaptchaException("验证码图片生成失败：" + exception.getMessage());
        }
        return result;
    }

    /**
     * 校验验证码，校验完成后立即删除缓存以防止重复使用。
     *
     * @param code 用户提交的验证码
     * @param uuid 验证码唯一标识
     */
    @Override
    public void checkCaptcha(String code, String uuid) {
        if (!Boolean.TRUE.equals(captchaProperties.getEnabled())) {
            return;
        }
        if (StringUtils.isEmpty(code) || StringUtils.isEmpty(uuid)) {
            throw new CaptchaException("验证码不能为空");
        }
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + uuid;
        String captcha = redisService.getCacheObject(verifyKey);
        if (captcha == null) {
            throw new CaptchaException("验证码已失效");
        }
        redisService.deleteObject(verifyKey);
        if (!code.equalsIgnoreCase(captcha)) {
            throw new CaptchaException("验证码错误");
        }
    }

    /**
     * 验证码生成结果
     *
     * @param answer 验证码答案
     * @param image  验证码图片
     */
    private record CaptchaContent(String answer, BufferedImage image) {
    }
}
