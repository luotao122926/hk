package com.hk.common.message.core.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 消息核心组件配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
@ComponentScan(basePackages = {"com.hk.common.message"})
@MapperScan(basePackages = "com.hk.common.message.core.persistence.mapper")
public class MessageCoreConfiguration {
}
