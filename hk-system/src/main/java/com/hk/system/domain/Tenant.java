package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 租户及业务数据源绑定实体。
 *
 * @author hk
 * @date 2026-08-13 00:00:00
 */
@Getter
@Setter
@TableName("sys_tenant")
public class Tenant extends BaseEntity {

    /**
     * 租户标识。
     */
    @TableId(value = "tenant_id", type = IdType.AUTO)
    private Long tenantId;

    /**
     * 租户编码。
     */
    @NotBlank(message = "租户编码不能为空")
    @Size(max = 64, message = "租户编码长度不能超过64个字符")
    private String tenantCode;

    /**
     * 租户名称。
     */
    @NotBlank(message = "租户名称不能为空")
    @Size(max = 128, message = "租户名称长度不能超过128个字符")
    private String tenantName;

    /**
     * 数据源配置标识快照。
     */
    private Long dataSourceId;

    /**
     * 关联的数据源键。
     */
    @NotBlank(message = "数据源键不能为空")
    @Size(max = 64, message = "数据源键长度不能超过64个字符")
    private String dataSourceKey;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 启用状态，0表示正常，1表示停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

}
