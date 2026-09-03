package com.hk.common.core.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.deser.jdk.JavaUtilDateDeserializer;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.jdk.JavaUtilDateSerializer;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * 公共 Jackson 3 自动配置。
 * <p>
 * Spring Boot 4 会创建唯一的 Web JsonMapper（类型为 JsonMapper 的 Bean），
 * 本配置通过日期格式模块 Bean 与构建自定义器对其定制，使请求反序列化与
 * 响应序列化统一使用默认日期时间格式与系统默认时区；业务代码直接注入
 * 该 JsonMapper 即可，不再维护独立的 ObjectMapper Bean。
 *
 * @author hk
 * @date 2026-07-23 10:30:00
 */
@AutoConfiguration
public class JacksonAutoConfiguration {

    /**
     * 默认日期时间格式。
     */
    private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * 将系统默认时区应用到 Spring Boot 创建的 Web JsonMapper，
     * 保证请求反序列化与响应序列化使用统一的时区。
     *
     * @return Jackson 3 对象转换器构建自定义器
     */
    @Bean
    public JsonMapperBuilderCustomizer hkJsonMapperBuilderCustomizer() {
        return builder -> builder.defaultTimeZone(TimeZone.getDefault());
    }

    /**
     * 组装公共日期格式模块：为未标注格式注解的 java.util.Date 提供默认日期时间格式。
     * 标注了 @JsonFormat 的字段仍以注解格式为准，内建序列化器与反序列化器
     * 支持按注解创建上下文实例。供自动配置与测试复用。
     *
     * @return 公共日期格式模块
     */
    @Bean
    public SimpleModule newDateModule() {
        SimpleDateFormat format = new SimpleDateFormat(DEFAULT_PATTERN);
        return new SimpleModule("dateModule")
                .addSerializer(Date.class, new JavaUtilDateSerializer(false, format))
                .addDeserializer(Date.class,
                        new JavaUtilDateDeserializer(JavaUtilDateDeserializer.instance, format, DEFAULT_PATTERN));
    }
}
