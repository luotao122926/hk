package com.hk.common.file.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

/**
 * 公共文件组件自动配置。
 *
 * @author hk
 * @date 2026-07-31 10:15:00
 */
@AutoConfiguration
@EnableConfigurationProperties(FileProperties.class)
@ComponentScan(basePackages = "com.hk.common.file")
public class FileAutoConfiguration {

}
