package com.hk.common.core.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 公共核心组件扫描配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
@ComponentScan(basePackages = {
        "com.hk.common.core.common",
        "com.hk.common.core.importer.service"
})
@MapperScan(basePackages = "com.hk.common.core.importer.mapper")
public class CommonCoreComponentConfiguration {
}
