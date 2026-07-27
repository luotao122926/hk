package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.datasource.config.DynamicDataSourceConfig;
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
public class SysDataSourceConfig extends DynamicDataSourceConfig {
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
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
