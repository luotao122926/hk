package com.hk.auth.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

import static com.google.code.kaptcha.Constants.*;

/**
 * 认证服务验证码生成器配置。
 *
 * @author hk
 * @date 2026-08-26 11:00:00
 */
@Configuration
public class CaptchaConfig {

    /**
     * 创建字符验证码生成器。
     *
     * @return 字符验证码生成器
     */
    @Bean(name = "captchaProducer")
    public DefaultKaptcha captchaProducer() {
        Properties properties = baseProperties();
        properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_COLOR, "black");
        properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_SIZE, "38");
        properties.setProperty(KAPTCHA_SESSION_CONFIG_KEY, "kaptchaCode");
        properties.setProperty(KAPTCHA_TEXTPRODUCER_CHAR_LENGTH, "4");
        properties.setProperty(KAPTCHA_OBSCURIFICATOR_IMPL,
                "com.google.code.kaptcha.impl.ShadowGimpy");
        return createProducer(properties);
    }

    /**
     * 创建数学验证码生成器。
     *
     * @return 数学验证码生成器
     */
    @Bean(name = "captchaProducerMath")
    public DefaultKaptcha captchaProducerMath() {
        Properties properties = baseProperties();
        properties.setProperty(KAPTCHA_BORDER_COLOR, "105,179,90");
        properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_COLOR, "blue");
        properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_SIZE, "35");
        properties.setProperty(KAPTCHA_SESSION_CONFIG_KEY, "kaptchaCodeMath");
        properties.setProperty(KAPTCHA_TEXTPRODUCER_IMPL, KaptchaTextCreator.class.getName());
        properties.setProperty(KAPTCHA_TEXTPRODUCER_CHAR_SPACE, "3");
        properties.setProperty(KAPTCHA_TEXTPRODUCER_CHAR_LENGTH, "6");
        properties.setProperty(KAPTCHA_NOISE_COLOR, "white");
        properties.setProperty(KAPTCHA_NOISE_IMPL, "com.google.code.kaptcha.impl.NoNoise");
        properties.setProperty(KAPTCHA_OBSCURIFICATOR_IMPL,
                "com.google.code.kaptcha.impl.ShadowGimpy");
        return createProducer(properties);
    }

    /**
     * 构建两类验证码共用的图片和字体配置。
     *
     * @return 验证码基础属性
     */
    private Properties baseProperties() {
        Properties properties = new Properties();
        properties.setProperty(KAPTCHA_BORDER, "yes");
        properties.setProperty(KAPTCHA_IMAGE_WIDTH, "160");
        properties.setProperty(KAPTCHA_IMAGE_HEIGHT, "60");
        properties.setProperty(KAPTCHA_TEXTPRODUCER_FONT_NAMES, "Arial,Courier");
        return properties;
    }

    /**
     * 根据属性创建验证码生成器。
     *
     * @param properties 验证码属性
     * @return 验证码生成器
     */
    private DefaultKaptcha createProducer(Properties properties) {
        DefaultKaptcha producer = new DefaultKaptcha();
        producer.setConfig(new Config(properties));
        return producer;
    }
}
