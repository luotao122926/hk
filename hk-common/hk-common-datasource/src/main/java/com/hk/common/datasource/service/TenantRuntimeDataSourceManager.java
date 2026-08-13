package com.hk.common.datasource.service;

import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import com.baomidou.dynamic.datasource.creator.druid.DruidConfig;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.model.TenantDataSourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 业务服务运行时动态数据源管理器。
 *
 * @author hk
 * @date 2026-08-13 00:00:00
 */
@Slf4j
public class TenantRuntimeDataSourceManager implements SmartInitializingSingleton {

    /**
     * 从系统库加载启用业务数据源的查询语句。
     */
    private static final String LOAD_SQL = """
            SELECT data_source_key, database_type, url, username, password, driver_class_name,
                   min_idle, max_active, max_wait, validation_query
            FROM sys_data_source_config
            WHERE status = ?
            """;

    /**
     * 数据源创建器。
     */
    private final DefaultDataSourceCreator dataSourceCreator;

    /**
     * 动态路由数据源。
     */
    private final DynamicRoutingDataSource routingDataSource;

    /**
     * 数据源键与运行配置映射。
     */
    private final Map<String, TenantDataSourceConfig> dataSourceConfigs = new ConcurrentHashMap<>();

    /**
     * 已加载数据源的连接配置指纹。
     */
    private final Map<String, Integer> configFingerprints = new ConcurrentHashMap<>();

    /**
     * 创建租户运行时数据源管理器。
     *
     * @param dataSourceCreator 数据源创建器
     * @param dataSource Spring 主数据源
     */
    public TenantRuntimeDataSourceManager(DefaultDataSourceCreator dataSourceCreator, DataSource dataSource) {
        this.dataSourceCreator = dataSourceCreator;
        if (!(dataSource instanceof DynamicRoutingDataSource dynamicRoutingDataSource)) {
            throw new ServiceException("当前业务服务未启用动态数据源");
        }
        this.routingDataSource = dynamicRoutingDataSource;
    }

    /**
     * 在所有单例创建完成后使用默认系统数据源加载业务数据源。
     */
    @Override
    public void afterSingletonsInstantiated() {
        refreshAll();
    }

    /**
     * 从默认系统数据源重新加载并注册全部启用业务数据源。
     */
    public synchronized void refreshAll() {
        Map<String, TenantDataSourceConfig> latest = loadFromSystemDataSource();
        for (TenantDataSourceConfig config : latest.values()) {
            ensureLoaded(config);
        }
        dataSourceConfigs.clear();
        dataSourceConfigs.putAll(latest);
        log.info("业务数据源初始化完成，启用数据源数量：{}", latest.size());
    }

    /**
     * 获取已注册业务数据源配置，未命中时由动态路由继续使用默认系统数据源。
     *
     * @param dataSourceKey 数据源键
     * @return 数据源配置，未注册时返回空
     */
    public TenantDataSourceConfig findDataSource(String dataSourceKey) {
        return dataSourceConfigs.get(dataSourceKey);
    }

    /**
     * 确保目标租户数据源已经注册。
     *
     * @param config 数据源运行配置
     */
    public void ensureLoaded(TenantDataSourceConfig config) {
        validate(config);
        int fingerprint = fingerprint(config);
        if (Objects.equals(configFingerprints.get(config.getDataSourceKey()), fingerprint)) {
            return;
        }
        synchronized (this) {
            if (Objects.equals(configFingerprints.get(config.getDataSourceKey()), fingerprint)) {
                return;
            }
            if (routingDataSource.getDataSources().containsKey(config.getDataSourceKey())
                    && !configFingerprints.containsKey(config.getDataSourceKey())) {
                throw new ServiceException("租户数据源键与静态数据源冲突：" + config.getDataSourceKey());
            }
            routingDataSource.addDataSource(config.getDataSourceKey(), createDataSource(config));
            configFingerprints.put(config.getDataSourceKey(), fingerprint);
            log.info("业务数据源加载成功，数据源键：{}", config.getDataSourceKey());
        }
    }

    /**
     * 使用当前无上下文时的默认系统数据源查询业务数据源配置。
     *
     * @return 数据源配置映射
     */
    private Map<String, TenantDataSourceConfig> loadFromSystemDataSource() {
        Map<String, TenantDataSourceConfig> configs = new ConcurrentHashMap<>();
        try (Connection connection = routingDataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(LOAD_SQL)) {
            statement.setString(1, UserConstants.NORMAL);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    TenantDataSourceConfig config = mapConfig(resultSet);
                    if (configs.put(config.getDataSourceKey(), config) != null) {
                        throw new ServiceException("业务数据源配置重复，数据源键：" + config.getDataSourceKey());
                    }
                }
            }
            return configs;
        } catch (SQLException exception) {
            throw new ServiceException("从系统数据源加载业务数据源配置失败：" + exception.getMessage());
        }
    }

    /**
     * 将系统库查询结果转换为运行配置。
     *
     * @param resultSet 查询结果
     * @return 运行配置
     * @throws SQLException 读取结果失败时抛出
     */
    private TenantDataSourceConfig mapConfig(ResultSet resultSet) throws SQLException {
        TenantDataSourceConfig config = new TenantDataSourceConfig();
        config.setDataSourceKey(resultSet.getString("data_source_key"));
        config.setDatabaseType(resultSet.getString("database_type"));
        config.setUrl(resultSet.getString("url"));
        config.setUsername(resultSet.getString("username"));
        config.setPassword(resultSet.getString("password"));
        config.setDriverClassName(resultSet.getString("driver_class_name"));
        config.setMinIdle(getNullableInteger(resultSet, "min_idle"));
        config.setMaxActive(getNullableInteger(resultSet, "max_active"));
        config.setMaxWait(getNullableInteger(resultSet, "max_wait"));
        config.setValidationQuery(resultSet.getString("validation_query"));
        return config;
    }

    /**
     * 读取允许为空的整数列。
     *
     * @param resultSet 查询结果
     * @param columnName 列名
     * @return 整数值，数据库值为空时返回空
     * @throws SQLException 读取结果失败时抛出
     */
    private Integer getNullableInteger(ResultSet resultSet, String columnName) throws SQLException {
        int value = resultSet.getInt(columnName);
        return resultSet.wasNull() ? null : value;
    }

    /**
     * 计算影响连接池行为的数据源配置指纹。
     *
     * @param config 数据源运行配置
     * @return 配置指纹
     */
    private int fingerprint(TenantDataSourceConfig config) {
        return Objects.hash(config.getDataSourceKey(), config.getDatabaseType(), config.getUrl(),
                config.getUsername(), config.getPassword(), config.getDriverClassName(), config.getMinIdle(),
                config.getMaxActive(), config.getMaxWait(), config.getValidationQuery());
    }

    /**
     * 创建租户业务数据源。
     *
     * @param config 数据源运行配置
     * @return 创建完成的数据源
     */
    private DataSource createDataSource(TenantDataSourceConfig config) {
        DataSourceProperty property = new DataSourceProperty();
        property.setPoolName(config.getDataSourceKey());
        property.setType(DruidDataSource.class);
        property.setDriverClassName(config.getDriverClassName());
        property.setUrl(config.getUrl());
        property.setUsername(config.getUsername());
        property.setPassword(config.getPassword());
        property.setP6spy(false);
        property.setSeata(false);
        DruidConfig druid = property.getDruid();
        druid.setMinIdle(defaultValue(config.getMinIdle(), 1));
        druid.setMaxActive(defaultValue(config.getMaxActive(), 20));
        druid.setMaxWait(defaultValue(config.getMaxWait(), 60000));
        druid.setValidationQuery(defaultText(config.getValidationQuery(), "SELECT 1"));
        druid.setTestWhileIdle(true);
        return dataSourceCreator.createDataSource(property);
    }

    /**
     * 校验数据源运行配置。
     *
     * @param config 数据源运行配置
     */
    private void validate(TenantDataSourceConfig config) {
        if (config == null || !hasText(config.getDataSourceKey()) || !hasText(config.getUrl())
                || !hasText(config.getUsername()) || !hasText(config.getDriverClassName())) {
            throw new ServiceException("租户业务数据源配置不完整");
        }
    }

    /**
     * 获取整数配置或默认值。
     *
     * @param value 原始值
     * @param defaultValue 默认值
     * @return 最终值
     */
    private Integer defaultValue(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * 获取文本配置或默认值。
     *
     * @param value 原始值
     * @param defaultValue 默认值
     * @return 最终值
     */
    private String defaultText(String value, String defaultValue) {
        return hasText(value) ? value : defaultValue;
    }

    /**
     * 判断文本是否包含有效内容。
     *
     * @param value 待判断文本
     * @return 包含有效内容时返回 true
     */
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
