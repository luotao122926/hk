package com.hk.common.file.config;

import com.hk.common.file.filter.RefererFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件过滤器配置。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Configuration
public class FileFilterConfig {
    /**
     * 公共文件组件配置属性。
     */
    private final FileProperties properties;

    /**
     * 创建文件过滤器配置。
     *
     * @param properties 公共文件组件配置属性
     */
    public FileFilterConfig(FileProperties properties) {
        this.properties = properties;
    }

    /**
     * 注册文件防盗链过滤器。
     *
     * @return 文件防盗链过滤器注册对象
     */
    @Bean
    @ConditionalOnProperty(prefix = "hk.file.referer", name = "enabled", havingValue = "true")
    public FilterRegistrationBean<RefererFilter> refererFilterRegistration() {
        FilterRegistrationBean<RefererFilter> registration = new FilterRegistrationBean<>();
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setFilter(new RefererFilter(properties.getReferer().getAllowedDomains()));
        registration.addUrlPatterns(properties.getLocal().getPrefix() + "/*");
        registration.setName("refererFilter");
        registration.setOrder(FilterRegistrationBean.HIGHEST_PRECEDENCE);
        return registration;
    }
}
