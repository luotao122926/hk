package com.hk.common.datasource.service;

import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import com.baomidou.dynamic.datasource.creator.druid.DruidConfig;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.config.DynamicDataSourceConfig;
import com.hk.common.datasource.domain.DynamicDataSourceRefreshResult;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 动态数据源运行时管理器。
 *
 * @author hk
 * @date 2026-07-24 16:00:00
 */
@Slf4j
public class DynamicDataSourceManager {
    /**
     * Dynamic Datasource 默认数据源创建器。
     */
    private final DefaultDataSourceCreator dataSourceCreator;
    /**
     * Dynamic Datasource 路由数据源。
     */
    private final DynamicRoutingDataSource routingDataSource;
    /**
     * 当前管理器注册的数据源键。
     */
    private final Set<String> runtimeDataSourceKeys = ConcurrentHashMap.newKeySet();

    /**
     * 创建动态数据源运行时管理器。
     *
     * @param dataSourceCreator 默认数据源创建器
     * @param dataSource Spring 主数据源
     */
    public DynamicDataSourceManager(DefaultDataSourceCreator dataSourceCreator, DataSource dataSource) {
        this.dataSourceCreator = dataSourceCreator;
        if (!(dataSource instanceof DynamicRoutingDataSource dynamicRoutingDataSource)) {
            throw new ServiceException("当前数据源未启用 Dynamic Datasource，无法进行运行时加载");
        }
        this.routingDataSource = dynamicRoutingDataSource;
    }

    /**
     * 加载或刷新单个动态数据源。
     *
     * @param config 动态数据源配置
     */
    public synchronized void load(DynamicDataSourceConfig config) {
        validateDataSourceKey(config.getDataSourceKey());
        DataSource createdDataSource = createAndValidateDataSource(config);
        routingDataSource.addDataSource(config.getDataSourceKey(), createdDataSource);
        runtimeDataSourceKeys.add(config.getDataSourceKey());
        log.info("动态数据源加载成功，数据源键：{}，数据库类型：{}", config.getDataSourceKey(), config.getDatabaseType());
    }

    /**
     * 测试动态数据源配置但不注册到路由数据源。
     *
     * @param config 动态数据源配置
     */
    public synchronized void test(DynamicDataSourceConfig config) {
        DataSource createdDataSource = createAndValidateDataSource(config);
        closeQuietly(createdDataSource);
    }

    /**
     * 卸载单个动态数据源。
     *
     * @param dataSourceKey 数据源键
     */
    public synchronized void unload(String dataSourceKey) {
        if (!runtimeDataSourceKeys.remove(dataSourceKey)) {
            return;
        }
        routingDataSource.removeDataSource(dataSourceKey);
        log.info("动态数据源卸载成功，数据源键：{}", dataSourceKey);
    }

    /**
     * 根据启用配置刷新全部动态数据源。
     *
     * @param configs 启用的数据源配置
     * @return 批量刷新结果
     */
    public synchronized DynamicDataSourceRefreshResult refresh(List<? extends DynamicDataSourceConfig> configs) {
        Set<String> configuredKeys = new HashSet<>();
        for (DynamicDataSourceConfig config : configs) {
            configuredKeys.add(config.getDataSourceKey());
        }
        List<String> staleKeys = runtimeDataSourceKeys.stream()
                .filter(dataSourceKey -> !configuredKeys.contains(dataSourceKey))
                .toList();
        staleKeys.forEach(this::unload);

        List<String> failureMessages = new ArrayList<>();
        int successCount = 0;
        for (DynamicDataSourceConfig config : configs) {
            try {
                load(config);
                successCount++;
            } catch (RuntimeException exception) {
                String failureMessage = config.getDataSourceKey() + "：" + exception.getMessage();
                failureMessages.add(failureMessage);
                log.error("动态数据源加载失败，数据源键：{}", config.getDataSourceKey(), exception);
            }
        }
        return new DynamicDataSourceRefreshResult(
                configs.size(), successCount, failureMessages.size(), getLoadedKeys(), failureMessages);
    }

    /**
     * 获取当前成功加载的数据源键。
     *
     * @return 当前成功加载的数据源键
     */
    public List<String> getLoadedKeys() {
        return runtimeDataSourceKeys.stream().sorted(Comparator.naturalOrder()).toList();
    }

    /**
     * 创建并验证数据源。
     *
     * @param config 动态数据源配置
     * @return 已通过连接校验的数据源
     */
    private DataSource createAndValidateDataSource(DynamicDataSourceConfig config) {
        DataSource createdDataSource = null;
        try {
            Class.forName(config.getDriverClassName());
            createdDataSource = dataSourceCreator.createDataSource(buildDataSourceProperty(config));
            try (Connection connection = createdDataSource.getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute(config.getValidationQuery());
            }
            return createdDataSource;
        } catch (Exception exception) {
            closeQuietly(createdDataSource);
            throw new ServiceException("数据源连接失败：" + safeMessage(exception));
        }
    }

    /**
     * 构建 Dynamic Datasource 数据源属性。
     *
     * @param config 动态数据源配置
     * @return Dynamic Datasource 数据源属性
     */
    private DataSourceProperty buildDataSourceProperty(DynamicDataSourceConfig config) {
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
        druid.setInitialSize(config.getInitialSize());
        druid.setMinIdle(config.getMinIdle());
        druid.setMaxActive(config.getMaxActive());
        druid.setMaxWait(config.getMaxWait());
        druid.setConnectTimeout(config.getConnectTimeout());
        druid.setSocketTimeout(config.getSocketTimeout());
        druid.setValidationQuery(config.getValidationQuery());
        druid.setTestWhileIdle(isEnabled(config.getTestWhileIdle()));
        druid.setTestOnBorrow(isEnabled(config.getTestOnBorrow()));
        druid.setTestOnReturn(isEnabled(config.getTestOnReturn()));
        druid.setKeepAlive(isEnabled(config.getKeepAlive()));
        druid.setTimeBetweenEvictionRunsMillis(config.getTimeBetweenEvictionRunsMillis());
        druid.setMinEvictableIdleTimeMillis(config.getMinEvictableIdleTimeMillis());
        druid.setMaxEvictableIdleTimeMillis(config.getMaxEvictableIdleTimeMillis());
        druid.setConnectionProperties(parseConnectionProperties(config.getConnectProperties()));
        return property;
    }

    /**
     * 校验数据源键不会覆盖静态数据源。
     *
     * @param dataSourceKey 数据源键
     */
    private void validateDataSourceKey(String dataSourceKey) {
        if (isBlank(dataSourceKey)) {
            throw new ServiceException("数据源键不能为空");
        }
        if (routingDataSource.getDataSources().containsKey(dataSourceKey)
                && !runtimeDataSourceKeys.contains(dataSourceKey)) {
            throw new ServiceException("数据源键已被静态数据源占用：" + dataSourceKey);
        }
    }

    /**
     * 解析 JDBC 扩展连接属性。
     *
     * @param connectionProperties 分号或换行分隔的连接属性
     * @return JDBC 扩展连接属性
     */
    private Properties parseConnectionProperties(String connectionProperties) {
        Properties properties = new Properties();
        if (isBlank(connectionProperties)) {
            return properties;
        }
        String[] entries = connectionProperties.split("[;\\r\\n]+");
        for (String entry : entries) {
            int separatorIndex = entry.indexOf('=');
            if (separatorIndex <= 0) {
                continue;
            }
            String key = entry.substring(0, separatorIndex).trim();
            String value = entry.substring(separatorIndex + 1).trim();
            if (!key.isEmpty()) {
                properties.setProperty(key, value);
            }
        }
        return properties;
    }

    /**
     * 将数据库字符开关转换为布尔值。
     *
     * @param value 数据库存储的开关值
     * @return 开启时返回 true
     */
    private boolean isEnabled(String value) {
        return "1".equals(value) || "true".equalsIgnoreCase(value) || "Y".equalsIgnoreCase(value);
    }

    /**
     * 安静关闭未注册或测试完成的数据源。
     *
     * @param dataSource 待关闭数据源
     */
    private void closeQuietly(DataSource dataSource) {
        if (!(dataSource instanceof AutoCloseable closeable)) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception exception) {
            log.warn("关闭临时动态数据源失败", exception);
        }
    }

    /**
     * 提取不包含敏感信息的异常消息。
     *
     * @param exception 数据源异常
     * @return 可返回给调用方的异常消息
     */
    private String safeMessage(Exception exception) {
        String message = exception.getMessage();
        return isBlank(message) ? exception.getClass().getSimpleName() : message;
    }

    /**
     * 判断字符串是否为空白。
     *
     * @param value 待判断字符串
     * @return 为空白时返回 true
     */
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
