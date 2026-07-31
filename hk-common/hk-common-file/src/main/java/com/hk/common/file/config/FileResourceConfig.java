package com.hk.common.file.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 本地文件资源映射配置。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Configuration
public class FileResourceConfig implements WebMvcConfigurer {
    /**
     * 公共文件组件配置属性。
     */
    private final FileProperties properties;

    /**
     * 创建本地文件资源映射配置。
     *
     * @param properties 公共文件组件配置属性
     */
    public FileResourceConfig(FileProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        FileProperties.Local local = properties.getLocal();
        registry.addResourceHandler(local.getPrefix() + "/**")
                .addResourceLocations("file:" + local.getPath() + File.separator);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping(properties.getLocal().getPrefix() + "/**")
                .allowedOrigins("*")
                .allowedMethods("GET");
    }
}
