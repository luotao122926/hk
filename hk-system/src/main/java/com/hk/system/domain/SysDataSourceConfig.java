package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 动态数据源配置实体。
 *
 * @author hk
 * @date 2026-07-24 16:00:00
 */
@Getter
@Setter
@TableName("sys_data_source_config")
public class SysDataSourceConfig extends BaseEntity {
    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;
    /**
     * 配置主键。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 租户编号。
     */
    private String tenantId;
    /**
     * 关联的业务系统编码。
     */
    @Size(max = 100, message = "业务系统编码长度不能超过100个字符")
    private String system;
    /**
     * Dynamic Datasource 使用的数据源键。
     */
    @NotBlank(message = "数据源键不能为空")
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_-]{0,63}$", message = "数据源键必须以字母开头，且只能包含字母、数字、下划线和短横线")
    private String dataSourceKey;
    /**
     * 数据库类型。
     */
    private String databaseType;
    /**
     * JDBC 连接地址。
     */
    @NotBlank(message = "数据库连接地址不能为空")
    @Size(max = 500, message = "数据库连接地址长度不能超过500个字符")
    private String url;
    /**
     * 数据库用户名。
     */
    @NotBlank(message = "数据库用户名不能为空")
    @Size(max = 100, message = "数据库用户名长度不能超过100个字符")
    private String username;
    /**
     * 数据库密码，仅允许请求写入，响应中不返回。
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(max = 255, message = "数据库密码长度不能超过255个字符")
    private String password;
    /**
     * JDBC 驱动类名。
     */
    @Size(max = 255, message = "JDBC驱动类名长度不能超过255个字符")
    private String driverClassName;
    /**
     * 初始化连接数。
     */
    private Integer initialSize;
    /**
     * 最小空闲连接数。
     */
    private Integer minIdle;
    /**
     * 最大活动连接数。
     */
    private Integer maxActive;
    /**
     * 获取连接最大等待时间。
     */
    private Integer maxWait;
    /**
     * 建立连接超时时间。
     */
    private Integer connectTimeout;
    /**
     * Socket 读取超时时间。
     */
    private Integer socketTimeout;
    /**
     * 连接校验 SQL。
     */
    @Size(max = 255, message = "连接校验SQL长度不能超过255个字符")
    private String validationQuery;
    /**
     * 空闲时是否校验连接。
     */
    private String testWhileIdle;
    /**
     * 获取连接时是否校验连接。
     */
    private String testOnBorrow;
    /**
     * 归还连接时是否校验连接。
     */
    private String testOnReturn;
    /**
     * 是否保持连接存活。
     */
    private String keepAlive;
    /**
     * 空闲连接检测间隔。
     */
    private Long timeBetweenEvictionRunsMillis;
    /**
     * 连接最小空闲时间。
     */
    private Long minEvictableIdleTimeMillis;
    /**
     * 连接最大空闲时间。
     */
    private Long maxEvictableIdleTimeMillis;
    /**
     * JDBC 扩展连接属性。
     */
    @Size(max = 1000, message = "连接扩展属性长度不能超过1000个字符")
    private String connectProperties;
    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
