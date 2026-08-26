package com.hk.auth.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 认证服务验证码配置。
 *
 * @author hk
 * @date 2026-08-26 11:00:00
 */
@Getter
@Setter
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "security.captcha")
public class CaptchaProperties {

    /**
     * 是否启用验证码。
     */
    private Boolean enabled = Boolean.TRUE;

    /**
     * 验证码类型，支持 math 和 char。
     */
    private String type = "math";
}
