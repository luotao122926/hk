package com.hk.common.core.config;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusPropertiesCustomizer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 公共基础 SQL 自动配置，不依赖各服务的 Mapper 路径扫描设置。
 *
 * @author hk
 * @date 2026-11-02
 */
@AutoConfiguration(beforeName = "com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration")
public class BaseSqlAutoConfiguration {

    /**
     * 在业务 XML 之前加载公共映射片段。
     *
     * @return 公共 SQL 配置定制器
     */
    @Bean
    public MybatisPlusPropertiesCustomizer baseSqlPropertiesCustomizer() {
        return properties -> {
            Set<String> locations = new LinkedHashSet<>();
            try {
                locations.add(new ClassPathResource("mapper/common/BaseSqlMapper.xml").getURI().toString());
                for (Resource resource : properties.resolveMapperLocations()) {
                    locations.add(resource.getURI().toString());
                }
            } catch (IOException exception) {
                throw new IllegalStateException("解析公共基础 SQL 映射路径失败", exception);
            }
            properties.setMapperLocations(locations.toArray(String[]::new));
        };
    }
}
