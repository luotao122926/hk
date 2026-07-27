package com.hk.common.datasource.config;

import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import com.hk.common.datasource.service.DynamicDataSourceManager;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;

/**
 * 动态数据源运行时管理自动配置。
 *
 * @author hk
 * @date 2026-07-24 17:00:00
 */
@AutoConfiguration(afterName = "com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceAutoConfiguration")
public class DynamicDataSourceRuntimeAutoConfiguration {
    /**
     * 创建动态数据源运行时管理器。
     *
     * @param dataSourceCreator Dynamic Datasource 默认数据源创建器
     * @param dataSource Spring 主数据源
     * @return 动态数据源运行时管理器
     */
    @Bean
    @ConditionalOnBean({DefaultDataSourceCreator.class, DataSource.class})
    @ConditionalOnMissingBean
    public DynamicDataSourceManager dynamicDataSourceManager(DefaultDataSourceCreator dataSourceCreator,
                                                              DataSource dataSource) {
        return new DynamicDataSourceManager(dataSourceCreator, dataSource);
    }
}
