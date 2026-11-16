package com.hk.common.datasource.tenant.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceAutoConfiguration;
import com.hk.common.datasource.tenant.service.TenantRuntimeDataSourceManager;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;

/**
 * 租户业务动态数据源自动配置。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
@AutoConfiguration(after = DynamicDataSourceAutoConfiguration.class)
@ConditionalOnClass(DynamicRoutingDataSource.class)
@ConditionalOnBean(DataSource.class)
public class TenantDataSourceAutoConfiguration {

    /**
     * 创建租户运行时数据源管理器。
     *
     * @param creator    数据源创建器
     * @param dataSource Spring 主数据源
     * @return 租户运行时数据源管理器
     */
    @Bean
    @ConditionalOnMissingBean
    public TenantRuntimeDataSourceManager tenantRuntimeDataSourceManager(DefaultDataSourceCreator creator,
                                                                         DataSource dataSource) {
        return new TenantRuntimeDataSourceManager(creator, dataSource);
    }

}
