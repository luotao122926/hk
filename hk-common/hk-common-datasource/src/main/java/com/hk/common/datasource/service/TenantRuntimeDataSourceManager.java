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
import java.sql.Statement;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 业务服务运行时动态数据源管理器。
 *
 * @author hk
 * @date 2026-08-14 10:50:51
 */
@Slf4j
public class TenantRuntimeDataSourceManager implements SmartInitializingSingleton {

    /**
     * 数据库连接和获取连接的最大等待毫秒数。
     */
    private static final int CONNECTION_TIMEOUT_MILLIS = 3000;

    /**
     * 数据库校验语句的最大执行秒数。
     */
    private static final int VALIDATION_QUERY_TIMEOUT_SECONDS = 3;

    /**
     * 数据库连接校验语句。
     */
    private static final String DEFAULT_VALIDATION_QUERY = "SELECT 1";

    /**
     * 单个数据源启动连接的最大尝试次数。
     */
    private static final int MAX_CONNECTION_ATTEMPTS = 3;

    /**
     * 成功连接校验结果的缓存毫秒数。
     */
    private static final long VALIDATION_CACHE_MILLIS = 30000L;

    /**
     * 从系统库加载启用业务数据源的查询语句。
     */
    private static final String LOAD_SQL = """
            SELECT data_source_key, url, username, password, driver_class_name,
                   min_idle, max_active, max_wait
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
     * 数据源成功连接校验缓存。
     */
    private final Map<String, ConnectionValidationCache> validationCaches = new ConcurrentHashMap<>();

    /**
     * 数据源连接校验锁，避免同一配置被并发重复校验。
     */
    private final Map<String, Object> validationLocks = new ConcurrentHashMap<>();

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
        Map<String, TenantDataSourceConfig> loaded = new ConcurrentHashMap<>();
        for (TenantDataSourceConfig config : latest.values()) {
            try {
                ensureLoaded(config);
                loaded.put(config.getDataSourceKey(), config);
            } catch (Exception exception) {
                log.error("业务数据源启动加载失败，已跳过该数据源，数据源键：{}，原因：{}",
                        config.getDataSourceKey(), exception.getMessage());
            }
        }
        dataSourceConfigs.clear();
        dataSourceConfigs.putAll(loaded);
        log.info("业务数据源初始化完成，配置数量：{}，成功数量：{}，失败数量：{}",
                latest.size(), loaded.size(), latest.size() - loaded.size());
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
     * 注册或更新指定的业务数据源。
     *
     * @param config 数据源运行配置
     */
    public synchronized void refreshDataSource(TenantDataSourceConfig config) {
        ensureLoaded(config);
        dataSourceConfigs.put(config.getDataSourceKey(), config);
    }

    /**
     * 移除指定的业务数据源及其运行配置缓存。
     *
     * @param dataSourceKey 数据源键
     */
    public synchronized void removeDataSource(String dataSourceKey) {
        if (hasText(dataSourceKey)) {
            return;
        }
        dataSourceConfigs.remove(dataSourceKey);
        configFingerprints.remove(dataSourceKey);
        validationCaches.remove(dataSourceKey);
        validationLocks.remove(dataSourceKey);
        if (routingDataSource.getDataSources().containsKey(dataSourceKey)) {
            routingDataSource.removeDataSource(dataSourceKey);
            log.info("业务数据源移除成功，数据源键：{}", dataSourceKey);
        }
    }

    /**
     * 校验指定业务数据源的数据库连通性。
     *
     * @param config 数据源运行配置
     * @throws ServiceException 配置不完整、连接失败或校验 SQL 执行失败时抛出
     */
    public void validateConnection(TenantDataSourceConfig config) {
        validateConnection(config, false);
    }

    /**
     * 强制实时校验指定业务数据源的数据库连通性。
     *
     * @param config 数据源运行配置
     * @throws ServiceException 配置不完整、连接失败或校验 SQL 执行失败时抛出
     */
    public void forceValidateConnection(TenantDataSourceConfig config) {
        validateConnection(config, true);
    }

    /**
     * 校验指定业务数据源的数据库连通性，并复用短时间内的成功结果。
     *
     * @param config 数据源运行配置
     * @param force 是否忽略成功校验缓存
     */
    private void validateConnection(TenantDataSourceConfig config, boolean force) {
        validate(config);
        int fingerprint = fingerprint(config);
        if (!force && isValidationCacheValid(config.getDataSourceKey(), fingerprint)) {
            return;
        }
        Object validationLock = validationLocks.computeIfAbsent(config.getDataSourceKey(), key -> new Object());
        synchronized (validationLock) {
            if (!force && isValidationCacheValid(config.getDataSourceKey(), fingerprint)) {
                return;
            }
            Exception lastException = null;
            for (int attempt = 1; attempt <= MAX_CONNECTION_ATTEMPTS; attempt++) {
                DataSource testDataSource = null;
                try {
                    testDataSource = createDataSource(config, true);
                    try (Connection connection = testDataSource.getConnection();
                         Statement statement = connection.createStatement()) {
                        statement.setQueryTimeout(VALIDATION_QUERY_TIMEOUT_SECONDS);
                        statement.execute(DEFAULT_VALIDATION_QUERY);
                    }
                    validationCaches.put(config.getDataSourceKey(),
                            new ConnectionValidationCache(fingerprint, System.currentTimeMillis()));
                    return;
                } catch (Exception exception) {
                    lastException = exception;
                    log.warn("数据源连接校验失败，数据源键：{}，尝试次数：{}/{}，原因：{}",
                            config.getDataSourceKey(), attempt, MAX_CONNECTION_ATTEMPTS, exception.getMessage());
                } finally {
                    if (testDataSource instanceof DruidDataSource druidDataSource) {
                        druidDataSource.close();
                    }
                }
            }
            validationCaches.remove(config.getDataSourceKey());
            throw new ServiceException("数据源连接校验失败，数据源键：" + config.getDataSourceKey()
                    + "，已达到最大尝试次数：" + MAX_CONNECTION_ATTEMPTS
                    + "，原因：" + lastException.getMessage());
        }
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
            validateConnection(config);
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
        config.setUrl(resultSet.getString("url"));
        config.setUsername(resultSet.getString("username"));
        config.setPassword(resultSet.getString("password"));
        config.setDriverClassName(resultSet.getString("driver_class_name"));
        config.setMinIdle(getNullableInteger(resultSet, "min_idle"));
        config.setMaxActive(getNullableInteger(resultSet, "max_active"));
        config.setMaxWait(getNullableInteger(resultSet, "max_wait"));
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
        return Objects.hash(config.getDataSourceKey(), config.getUrl(),
                config.getUsername(), config.getPassword(), config.getDriverClassName(), config.getMinIdle(),
                config.getMaxActive(), config.getMaxWait());
    }

    /**
     * 创建租户业务数据源。
     *
     * @param config 数据源运行配置
     * @return 创建完成的数据源
     */
    private DataSource createDataSource(TenantDataSourceConfig config) {
        return createDataSource(config, false);
    }

    /**
     * 根据使用场景创建租户业务数据源。
     *
     * @param config 数据源运行配置
     * @param validationOnly 是否仅用于连接校验
     * @return 创建完成的数据源
     */
    private DataSource createDataSource(TenantDataSourceConfig config, boolean validationOnly) {
        DataSourceProperty property = new DataSourceProperty();
        property.setPoolName(config.getDataSourceKey());
        property.setType(DruidDataSource.class);
        property.setDriverClassName(config.getDriverClassName());
        property.setUrl(disableDriverReconnect(config.getUrl()));
        property.setUsername(config.getUsername());
        property.setPassword(config.getPassword());
        property.setP6spy(false);
        property.setSeata(false);
        DruidConfig druid = property.getDruid();
        druid.setInitialSize(0);
        druid.setMinIdle(validationOnly ? 0 : defaultValue(config.getMinIdle(), 1));
        druid.setMaxActive(defaultValue(config.getMaxActive(), 20));
        druid.setMaxWait(Math.min(defaultValue(config.getMaxWait(), CONNECTION_TIMEOUT_MILLIS),
                CONNECTION_TIMEOUT_MILLIS));
        druid.setValidationQuery(DEFAULT_VALIDATION_QUERY);
        druid.setValidationQueryTimeout(VALIDATION_QUERY_TIMEOUT_SECONDS);
        druid.setTestWhileIdle(!validationOnly);
        druid.setKeepAlive(false);
        druid.setAsyncInit(false);
        druid.setConnectTimeout(CONNECTION_TIMEOUT_MILLIS);
        druid.setSocketTimeout(CONNECTION_TIMEOUT_MILLIS);
        druid.setFailFast(true);
        druid.setBreakAfterAcquireFailure(true);
        druid.setConnectionErrorRetryAttempts(validationOnly ? 0 : MAX_CONNECTION_ATTEMPTS - 1);
        return dataSourceCreator.createDataSource(property);
    }

    /**
     * 禁用 JDBC 地址中已经启用的驱动自动重连参数，避免一次连接请求被驱动重复执行。
     *
     * @param url JDBC 连接地址
     * @return 处理后的 JDBC 连接地址
     */
    private String disableDriverReconnect(String url) {
        if (hasText(url)) {
            return url;
        }
        if (url.matches("(?i).*([?&])autoReconnect=[^&]*.*")) {
            return url.replaceAll("(?i)([?&])autoReconnect=[^&]*", "$1autoReconnect=false");
        }
        return url;
    }

    /**
     * 判断指定配置是否存在未过期的成功连接校验结果。
     *
     * @param dataSourceKey 数据源键
     * @param fingerprint 连接配置指纹
     * @return 缓存有效时返回 true
     */
    private boolean isValidationCacheValid(String dataSourceKey, int fingerprint) {
        ConnectionValidationCache cache = validationCaches.get(dataSourceKey);
        return cache != null && cache.fingerprint() == fingerprint
                && System.currentTimeMillis() - cache.validatedAt() <= VALIDATION_CACHE_MILLIS;
    }

    /**
     * 校验数据源运行配置。
     *
     * @param config 数据源运行配置
     */
    private void validate(TenantDataSourceConfig config) {
        if (config == null || hasText(config.getDataSourceKey()) || hasText(config.getUrl())
                || hasText(config.getUsername()) || hasText(config.getDriverClassName())) {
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
     * 判断文本是否包含有效内容。
     *
     * @param value 待判断文本
     * @return 包含有效内容时返回 true
     */
    private boolean hasText(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * 成功连接校验缓存。
     *
     * @param fingerprint 连接配置指纹
     * @param validatedAt 校验完成时间戳
     * @author hk
     * @date 2026-08-13 16:00:00
     */
    private record ConnectionValidationCache(int fingerprint, long validatedAt) {
    }
}
