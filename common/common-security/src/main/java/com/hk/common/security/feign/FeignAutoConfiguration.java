package com.hk.common.security.feign;

import feign.RequestInterceptor;
import feign.codec.Decoder;
import feign.optionals.OptionalDecoder;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.openfeign.FeignFormatterRegistrar;
import org.springframework.cloud.openfeign.support.FeignHttpMessageConverters;
import org.springframework.cloud.openfeign.support.ResponseEntityDecoder;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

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
     * 创建支持 AjaxResult 泛型数据的 Feign 解码器。
     *
     * @param messageConverters Feign HTTP 消息转换器
     * @param objectMapper      Jackson 对象转换器
     * @return Feign 响应解码器
     */
    @Bean
    public Decoder ajaxResultFeignDecoder(ObjectProvider<FeignHttpMessageConverters> messageConverters,
                                          ObjectMapper objectMapper) {
        Decoder springDecoder = new SpringDecoder(messageConverters);
        Decoder ajaxResultDecoder = new AjaxResultFeignDecoder(objectMapper, springDecoder);
        return new OptionalDecoder(new ResponseEntityDecoder(ajaxResultDecoder));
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
