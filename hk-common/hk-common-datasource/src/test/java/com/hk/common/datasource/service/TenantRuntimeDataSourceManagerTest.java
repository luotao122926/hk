package com.hk.common.datasource.service;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.model.TenantDataSourceConfig;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.sql.DataSource;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 运行时业务数据源注册表测试。
 *
 * @author hk
 * @date 2026-08-17 10:04:00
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

    /**
     * 验证业务数据源创建成功后加入动态路由。
     */
    @Test
    void shouldRegisterCreatedDataSource() {
        DefaultDataSourceCreator creator = mock(DefaultDataSourceCreator.class);
        DynamicRoutingDataSource routingDataSource = mock(DynamicRoutingDataSource.class);
        DataSource dataSource = mock(DataSource.class);
        when(routingDataSource.getDataSources()).thenReturn(Map.of());
        when(creator.createDataSource(any())).thenReturn(dataSource);
        TenantRuntimeDataSourceManager manager = new TenantRuntimeDataSourceManager(creator, routingDataSource);

        manager.registerDataSource(dataSourceConfig());

        ArgumentCaptor<DataSourceProperty> propertyCaptor = ArgumentCaptor.forClass(DataSourceProperty.class);
        verify(creator).createDataSource(propertyCaptor.capture());
        assertEquals(Boolean.FALSE, propertyCaptor.getValue().getLazy());
        assertEquals(Integer.valueOf(1), propertyCaptor.getValue().getDruid().getInitialSize());
        verify(routingDataSource).addDataSource("hk", dataSource);
    }

    /**
     * 验证业务数据源创建失败时不加入动态路由。
     */
    @Test
    void shouldSkipRegistrationWhenCreationFails() {
        DefaultDataSourceCreator creator = mock(DefaultDataSourceCreator.class);
        DynamicRoutingDataSource routingDataSource = mock(DynamicRoutingDataSource.class);
        when(routingDataSource.getDataSources()).thenReturn(Map.of());
        when(creator.createDataSource(any())).thenThrow(new ServiceException("连接失败"));
        TenantRuntimeDataSourceManager manager = new TenantRuntimeDataSourceManager(creator, routingDataSource);

        assertThrows(ServiceException.class, () -> manager.registerDataSource(dataSourceConfig()));

        verify(routingDataSource, never()).addDataSource(any(), any());
    }

    /**
     * 创建测试使用的数据源配置。
     *
     * @return 完整的数据源配置
     */
    private TenantDataSourceConfig dataSourceConfig() {
        TenantDataSourceConfig config = new TenantDataSourceConfig();
        config.setDataSourceKey("hk");
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setUrl("jdbc:mysql://127.0.0.1:3306/hk");
        config.setUsername("root");
        config.setPassword("password");
        return config;
    }
}
