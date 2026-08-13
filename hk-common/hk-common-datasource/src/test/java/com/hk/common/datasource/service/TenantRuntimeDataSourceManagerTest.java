package com.hk.common.datasource.service;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

/**
 * 运行时业务数据源注册表测试。
 *
 * @author hk
 * @date 2026-08-13 00:00:00
 */
class TenantRuntimeDataSourceManagerTest {

    /**
     * 验证数据源键映射缺失时返回空，由动态路由使用默认系统数据源。
     */
    @Test
    void shouldUsePrimaryDataSourceWhenDataSourceMappingIsMissing() {
        TenantRuntimeDataSourceManager manager = new TenantRuntimeDataSourceManager(
                mock(DefaultDataSourceCreator.class), mock(DynamicRoutingDataSource.class));

        assertNull(manager.findDataSource("tenant:999"));
    }
}
