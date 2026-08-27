package com.hk.common.security.feign;

import feign.RequestInterceptor;
import org.springframework.cloud.openfeign.FeignFormatterRegistrar;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 公共组件配置。
 *
 * @author hk
 * @date 2026-08-27 15:00:00
 */
@Configuration
public class FeignAutoConfiguration {

    /**
     * 注册 Feign 请求上下文透传拦截器。
     *
     * @return Feign 请求拦截器
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new FeignRequestInterceptor();
    }

    /**
     * 将 Class 请求参数格式化为不带 class 前缀的全限定类名。
     *
     * @return Feign 参数格式化注册器
     */
    @Bean
    public FeignFormatterRegistrar classParameterFormatterRegistrar() {
        return registry -> registry.addConverter(Class.class, String.class,
                source -> ((Class<?>) source).getName());
    }
}
