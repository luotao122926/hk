package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 业务数据源配置实体。
 *
 * @author hk
 * @date 2026-08-14 10:50:51
 */
@Getter
@Setter
@TableName("sys_data_source_config")
public class DataSourceConfig extends BaseEntity {

    /**
     * 配置标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 动态数据源键。
     */
    private String dataSourceKey;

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
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    /**
     * JDBC 驱动类名。
     */
    private String driverClassName;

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
     * 启用状态，0表示正常，1表示停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
