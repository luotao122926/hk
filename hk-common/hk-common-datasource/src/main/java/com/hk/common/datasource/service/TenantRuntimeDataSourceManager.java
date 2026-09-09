package com.hk.common.datasource.service;

import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import com.baomidou.dynamic.datasource.creator.druid.DruidConfig;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.datasource.model.TenantDataSourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 业务服务运行时动态数据源管理器。
 *
 * <p>
 * 该管理器负责从主库加载租户数据源配置、注册运行时数据源，并在应用启动完成后异步预热主库
 * 与租户库连接。
 * </p>
 *
 * @author hk
 * @date 2026-09-08 13:00:00
 */
@Slf4j
public class TenantRuntimeDataSourceManager implements SmartInitializingSingleton,
        ApplicationListener<ApplicationReadyEvent>, DisposableBean {

    /**
     * 数据库连接和获取连接的最大等待毫秒数。
     */
    private static final int CONNECTION_TIMEOUT_MILLIS = 3000;

    /**
     * 连接池获取连接的默认最小等待毫秒数。
     */
    private static final int POOL_ACQUIRE_TIMEOUT_MILLIS = 5000;

    /**
     * 连接池获取连接的最大等待毫秒数。
     */
    private static final int MAX_POOL_ACQUIRE_TIMEOUT_MILLIS = 10000;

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
     * 从系统库加载启用业务数据源的查询语句。
     */
    private static final String LOAD_SQL = """
            SELECT data_source_key, url, username, password, driver_class_name,
                   min_idle, max_active, max_wait
            FROM sys_data_source_config
            WHERE status = ?
            """;

    /**
     * 预热线程名称。
     */
    private static final String WARMUP_THREAD_NAME = "tenant-data-source-warmup";

    /**
     * 连接池空闲连接检测间隔毫秒数。
     */
    private static final long EVICTION_RUN_INTERVAL_MILLIS = 60000L;

    /**
     * 连接池允许连接保持空闲的最短毫秒数。
     */
    private static final long MIN_EVICTABLE_IDLE_TIME_MILLIS = 1800000L;

    /**
     * 连接池允许连接保持空闲的最长毫秒数。
     */
    private static final long MAX_EVICTABLE_IDLE_TIME_MILLIS = 3600000L;

    /**
     * Druid 保活连接的最小间隔毫秒数。
     */
    private static final long KEEP_ALIVE_BETWEEN_TIME_MILLIS = 60000L;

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
     * 数据源预热线程池。
     */
    private final ExecutorService warmupExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, WARMUP_THREAD_NAME);
        thread.setDaemon(true);
        return thread;
    });

    /**
     * 创建租户运行时数据源管理器。
     *
     * @param dataSourceCreator 数据源创建器
     * @param dataSource        Spring 主数据源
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
        tuneExistingDataSources();
        Map<String, TenantDataSourceConfig> latest = loadFromSystemDataSource();
        int loadedCount = 0;
        for (TenantDataSourceConfig config : latest.values()) {
            try {
                registerDataSource(config);
                loadedCount++;
            } catch (Exception exception) {
                log.error("业务数据源启动加载失败，已跳过该数据源，数据源键：{}，原因：{}",
                        config.getDataSourceKey(), exception.getMessage());
            }
        }
        log.info("业务数据源初始化完成，配置数量：{}，成功数量：{}，失败数量：{}",
                latest.size(), loadedCount, latest.size() - loadedCount);
    }

    /**
     * 应用启动完成后异步预热主库和租户库连接。
     *
     * @param event 应用启动完成事件
     */
    @Override
    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {
        CompletableFuture.runAsync(this::warmupAllDataSources, warmupExecutor)
                .exceptionally(exception -> {
                    log.error("数据源预热任务执行失败，原因：{}", exception.getMessage(), exception);
                    return null;
                });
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
     * 移除指定的业务数据源及其运行配置缓存。
     *
     * @param dataSourceKey 数据源键
     */
    public synchronized void removeDataSource(String dataSourceKey) {
        if (StringUtils.isBlank(dataSourceKey)) {
            return;
        }
        dataSourceConfigs.remove(dataSourceKey);
        configFingerprints.remove(dataSourceKey);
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
        validate(config);
        Exception lastException = null;
        for (int attempt = 1; attempt <= MAX_CONNECTION_ATTEMPTS; attempt++) {
            try {
                Class.forName(config.getDriverClassName());
                Properties connectionProperties = new Properties();
                connectionProperties.setProperty("user", config.getUsername());
                connectionProperties.setProperty("password", Objects.toString(config.getPassword(), ""));
                try (Connection connection = DriverManager.getConnection(config.getUrl(), connectionProperties);
                     Statement statement = connection.createStatement()) {
                    statement.setQueryTimeout(VALIDATION_QUERY_TIMEOUT_SECONDS);
                    statement.execute(DEFAULT_VALIDATION_QUERY);
                }
                return;
            } catch (Exception exception) {
                lastException = exception;
                log.warn("数据源连接校验失败，数据源键：{}，尝试次数：{}/{}，原因：{}",
                        config.getDataSourceKey(), attempt, MAX_CONNECTION_ATTEMPTS, exception.getMessage());
            }
        }
        throw new ServiceException("数据源连接校验失败，数据源键：" + config.getDataSourceKey()
                + "，已达到最大尝试次数：" + MAX_CONNECTION_ATTEMPTS
                + "，原因：" + lastException.getMessage());
    }

    /**
     * 注册或替换目标租户数据源，不执行数据库连接校验。
     *
     * @param config 数据源运行配置
     */
    public synchronized void registerDataSource(TenantDataSourceConfig config) {
        validate(config);
        int fingerprint = fingerprint(config);
        if (Objects.equals(configFingerprints.get(config.getDataSourceKey()), fingerprint)) {
            return;
        }
        if (routingDataSource.getDataSources().containsKey(config.getDataSourceKey())
                && !configFingerprints.containsKey(config.getDataSourceKey())) {
            dataSourceConfigs.put(config.getDataSourceKey(), config);
            tuneDataSource(routingDataSource.getDataSources().get(config.getDataSourceKey()));
            configFingerprints.put(config.getDataSourceKey(), fingerprint);
            log.info("业务数据源复用已存在连接池，数据源键：{}", config.getDataSourceKey());
            return;
        }
        routingDataSource.addDataSource(config.getDataSourceKey(), createDataSource(config));
        configFingerprints.put(config.getDataSourceKey(), fingerprint);
        dataSourceConfigs.put(config.getDataSourceKey(), config);
        log.info("业务数据源加载成功，数据源键：{}", config.getDataSourceKey());
    }

    /**
     * 预热主库和所有租户库连接。
     */
    private void warmupAllDataSources() {
        warmupPrimaryDataSource();
        warmupTenantDataSources();
    }

    /**
     * 预热当前服务的主数据源连接。
     */
    private void warmupPrimaryDataSource() {
        warmupByConnection(null, "主数据源");
    }

    /**
     * 预热已注册的所有租户数据源连接。
     */
    private void warmupTenantDataSources() {
        List<TenantDataSourceConfig> configs = new ArrayList<>(dataSourceConfigs.values());
        configs.sort(Comparator.comparing(TenantDataSourceConfig::getDataSourceKey));
        for (TenantDataSourceConfig config : configs) {
            warmupByConnection(config.getDataSourceKey(), "租户数据源");
        }
    }

    /**
     * 按指定数据源键进行连接预热。
     *
     * @param dataSourceKey 数据源键，空值时表示使用主数据源
     * @param label         日志标识
     */
    private void warmupByConnection(String dataSourceKey, String label) {
        boolean pushContext = StringUtils.isNotBlank(dataSourceKey);
        if (pushContext) {
            DynamicDataSourceContextHolder.push(dataSourceKey);
        }
        try (Connection connection = routingDataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.setQueryTimeout(VALIDATION_QUERY_TIMEOUT_SECONDS);
            statement.execute(DEFAULT_VALIDATION_QUERY);
            if (pushContext) {
                log.info("{}预热成功，数据源键：{}", label, dataSourceKey);
            } else {
                log.info("{}预热成功", label);
            }
        } catch (Exception exception) {
            if (pushContext) {
                log.warn("{}预热失败，数据源键：{}，原因：{}", label, dataSourceKey, exception.getMessage());
            } else {
                log.warn("{}预热失败，原因：{}", label, exception.getMessage());
            }
        } finally {
            if (pushContext) {
                DynamicDataSourceContextHolder.poll();
            }
        }
    }

    /**
     * 统一调整启动时已经存在的数据源连接池参数，覆盖主库及静态从库配置。
     */
    private void tuneExistingDataSources() {
        routingDataSource.getDataSources().values().forEach(this::tuneDataSource);
    }

    /**
     * 调整单个 Druid 数据源的保活与连接校验策略。
     *
     * @param dataSource 待调整的数据源
     */
    private void tuneDataSource(DataSource dataSource) {
        if (!(dataSource instanceof DruidDataSource druid)) {
            return;
        }
        druid.setMinIdle(Math.max(1, druid.getMinIdle()));
        druid.setKeepAlive(true);
        druid.setKeepAliveBetweenTimeMillis(KEEP_ALIVE_BETWEEN_TIME_MILLIS);
        druid.setTimeBetweenEvictionRunsMillis(EVICTION_RUN_INTERVAL_MILLIS);
        druid.setMinEvictableIdleTimeMillis(MIN_EVICTABLE_IDLE_TIME_MILLIS);
        druid.setMaxEvictableIdleTimeMillis(MAX_EVICTABLE_IDLE_TIME_MILLIS);
        druid.setValidationQuery(DEFAULT_VALIDATION_QUERY);
        druid.setValidationQueryTimeout(VALIDATION_QUERY_TIMEOUT_SECONDS);
        druid.setTestWhileIdle(true);
        druid.setTestOnBorrow(true);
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
     * @param resultSet  查询结果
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
     * 创建租户业务数据源连接池。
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
        property.setLazy(false);
        DruidConfig druid = property.getDruid();
        druid.setInitialSize(1);
        druid.setMinIdle(defaultValue(config.getMinIdle(), 1));
        druid.setMaxActive(defaultValue(config.getMaxActive(), 20));
        druid.setMaxWait(Math.max(POOL_ACQUIRE_TIMEOUT_MILLIS,
                Math.min(defaultValue(config.getMaxWait(), POOL_ACQUIRE_TIMEOUT_MILLIS),
                        MAX_POOL_ACQUIRE_TIMEOUT_MILLIS)));
        druid.setValidationQuery(DEFAULT_VALIDATION_QUERY);
        druid.setValidationQueryTimeout(VALIDATION_QUERY_TIMEOUT_SECONDS);
        druid.setTestWhileIdle(true);
        druid.setTestOnBorrow(true);
        druid.setKeepAlive(true);
        druid.setKeepAliveBetweenTimeMillis(KEEP_ALIVE_BETWEEN_TIME_MILLIS);
        druid.setTimeBetweenEvictionRunsMillis(EVICTION_RUN_INTERVAL_MILLIS);
        druid.setMinEvictableIdleTimeMillis(MIN_EVICTABLE_IDLE_TIME_MILLIS);
        druid.setMaxEvictableIdleTimeMillis(MAX_EVICTABLE_IDLE_TIME_MILLIS);
        druid.setAsyncInit(false);
        druid.setConnectTimeout(CONNECTION_TIMEOUT_MILLIS);
        druid.setSocketTimeout(CONNECTION_TIMEOUT_MILLIS);
        druid.setFailFast(true);
        druid.setBreakAfterAcquireFailure(true);
        druid.setConnectionErrorRetryAttempts(0);
        return dataSourceCreator.createDataSource(property);
    }

    /**
     * 校验数据源运行配置。
     *
     * @param config 数据源运行配置
     */
    private void validate(TenantDataSourceConfig config) {
        if (config == null || StringUtils.isBlank(config.getDataSourceKey()) || StringUtils.isBlank(config.getUrl())
                || StringUtils.isBlank(config.getUsername()) || StringUtils.isBlank(config.getDriverClassName())) {
            throw new ServiceException("租户业务数据源配置不完整");
        }
    }

    /**
     * 获取整数配置或默认值。
     *
     * @param value        原始值
     * @param defaultValue 默认值
     * @return 最终值
     */
    private Integer defaultValue(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * 关闭预热线程池，避免应用退出时遗留后台线程。
     */
    @Override
    public void destroy() {
        warmupExecutor.shutdownNow();
    }
}
