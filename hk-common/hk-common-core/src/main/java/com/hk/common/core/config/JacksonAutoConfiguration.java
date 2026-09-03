package com.hk.common.core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import java.text.SimpleDateFormat;
import java.util.TimeZone;

/**
 * 公共 Jackson 2 对象转换器自动配置。
 *
 * @author hk
 * @date 2026-08-19 13:30:00
 */
@AutoConfiguration
public class JacksonAutoConfiguration {

    /**
     * 创建公共 ObjectMapper，并自动加载时间和扩展类型模块。
     *
     * @return 公共 Jackson 2 对象转换器
     */
    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = JsonMapper.builder().build();
        objectMapper.findAndRegisterModules();
        objectMapper.setTimeZone(TimeZone.getDefault());
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        return objectMapper;
    }
}
