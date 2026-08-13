package com.hk.common.datasource.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 业务动态数据源运行配置。
 *
 * @author hk
 * @date 2026-08-13 00:00:00
 */
@Getter
@Setter
public class TenantDataSourceConfig implements Serializable {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 动态数据源键。
     */
    private String dataSourceKey;

    /**
     * 数据库类型。
     */
    private String databaseType;

    /**
     * JDBC 连接地址。
     */
    private String url;

    /**
     * 数据库用户名。
     */
    private String username;

    /**
     * 数据库密码。
     */
    private String password;

    /**
     * JDBC 驱动类名。
     */
    private String driverClassName;

    /**
     * 最大活动连接数。
     */
    private Integer maxActive;

    /**
     * 最小空闲连接数。
     */
    private Integer minIdle;

    /**
     * 获取连接最大等待时间。
     */
    private Integer maxWait;

    /**
     * 连接校验 SQL。
     */
    private String validationQuery;
}
