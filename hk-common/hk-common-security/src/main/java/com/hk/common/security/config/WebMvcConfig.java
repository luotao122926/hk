package com.hk.common.security.config;

import com.hk.common.security.interceptor.HeaderInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 安全拦截器配置。
 *
 * @author hk
 * @date 2026-07-30 13:00:00
 */
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 注册请求头安全上下文拦截器。
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(getHeaderInterceptor())
                .addPathPatterns("/**")
                .order(-10);
    }

    /**
     * 创建请求头安全上下文拦截器。
     *
     * @return 请求头安全上下文拦截器
     */
    public HeaderInterceptor getHeaderInterceptor() {
        return new HeaderInterceptor();
    }

}
