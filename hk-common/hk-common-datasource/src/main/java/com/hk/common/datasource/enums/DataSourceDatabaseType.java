package com.hk.common.datasource.enums;

import com.hk.common.core.exception.ServiceException;

import java.util.Locale;

/**
 * 动态数据源支持的数据库类型。
 *
 * @author hk
 * @date 2026-07-24 16:00:00
 */
public enum DataSourceDatabaseType {
    /**
     * MySQL 数据库。
     */
    MYSQL("MYSQL", "com.mysql.cj.jdbc.Driver", "SELECT 1", "jdbc:mysql:"),
    /**
     * Oracle 数据库。
     */
    ORACLE("ORACLE", "oracle.jdbc.OracleDriver", "SELECT 1 FROM DUAL", "jdbc:oracle:"),
    /**
     * PostgreSQL 数据库。
     */
    POSTGRESQL("POSTGRESQL", "org.postgresql.Driver", "SELECT 1", "jdbc:postgresql:");

    /**
     * 数据库存储编码。
     */
    private final String code;
    /**
     * 默认 JDBC 驱动类名。
     */
    private final String driverClassName;
    /**
     * 默认连接校验 SQL。
     */
    private final String validationQuery;
    /**
     * JDBC 地址前缀。
     */
    private final String jdbcUrlPrefix;

    /**
     * 创建数据库类型定义。
     *
     * @param code 数据库存储编码
     * @param driverClassName 默认 JDBC 驱动类名
     * @param validationQuery 默认连接校验 SQL
     * @param jdbcUrlPrefix JDBC 地址前缀
     */
    DataSourceDatabaseType(String code, String driverClassName, String validationQuery, String jdbcUrlPrefix) {
        this.code = code;
        this.driverClassName = driverClassName;
        this.validationQuery = validationQuery;
        this.jdbcUrlPrefix = jdbcUrlPrefix;
    }

    /**
     * 根据显式配置或 JDBC 地址解析数据库类型。
     *
     * @param configuredType 显式配置的数据库类型
     * @param jdbcUrl JDBC 连接地址
     * @return 解析后的数据库类型
     */
    public static DataSourceDatabaseType resolve(String configuredType, String jdbcUrl) {
        DataSourceDatabaseType databaseType = isBlank(configuredType)
                ? resolveByJdbcUrl(jdbcUrl)
                : resolveByCode(configuredType);
        databaseType.validateJdbcUrl(jdbcUrl);
        return databaseType;
    }

    /**
     * 根据数据库编码解析数据库类型。
     *
     * @param configuredType 数据库类型编码
     * @return 解析后的数据库类型
     */
    private static DataSourceDatabaseType resolveByCode(String configuredType) {
        String normalizedType = configuredType.trim().toUpperCase(Locale.ROOT);
        if ("PGSQL".equals(normalizedType) || "POSTGRES".equals(normalizedType)) {
            normalizedType = POSTGRESQL.code;
        }
        for (DataSourceDatabaseType databaseType : values()) {
            if (databaseType.code.equals(normalizedType)) {
                return databaseType;
            }
        }
        throw new ServiceException("不支持的数据库类型：" + configuredType);
    }

    /**
     * 根据 JDBC 地址解析数据库类型。
     *
     * @param jdbcUrl JDBC 连接地址
     * @return 解析后的数据库类型
     */
    private static DataSourceDatabaseType resolveByJdbcUrl(String jdbcUrl) {
        if (isBlank(jdbcUrl)) {
            throw new ServiceException("数据库连接地址不能为空");
        }
        String normalizedUrl = jdbcUrl.trim().toLowerCase(Locale.ROOT);
        for (DataSourceDatabaseType databaseType : values()) {
            if (normalizedUrl.startsWith(databaseType.jdbcUrlPrefix)) {
                return databaseType;
            }
        }
        throw new ServiceException("无法根据 JDBC 地址识别数据库类型");
    }

    /**
     * 校验 JDBC 地址是否与数据库类型匹配。
     *
     * @param jdbcUrl JDBC 连接地址
     */
    private void validateJdbcUrl(String jdbcUrl) {
        if (isBlank(jdbcUrl)) {
            throw new ServiceException("数据库连接地址不能为空");
        }
        if (!jdbcUrl.trim().toLowerCase(Locale.ROOT).startsWith(jdbcUrlPrefix)) {
            throw new ServiceException("数据库类型 " + code + " 与 JDBC 地址不匹配");
        }
    }

    /**
     * 判断字符串是否为空白。
     *
     * @param value 待判断字符串
     * @return 为空白时返回 true
     */
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * 获取数据库存储编码。
     *
     * @return 数据库存储编码
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取默认 JDBC 驱动类名。
     *
     * @return 默认 JDBC 驱动类名
     */
    public String getDriverClassName() {
        return driverClassName;
    }

    /**
     * 获取默认连接校验 SQL。
     *
     * @return 默认连接校验 SQL
     */
    public String getValidationQuery() {
        return validationQuery;
    }
}
