package com.hk.common.log.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 公共日志组件配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
@ComponentScan(basePackages = "com.hk.common.log")
@MapperScan(basePackages = "com.hk.common.log.mapper")
public class LogAutoConfiguration {
}
