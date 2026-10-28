package com.hk.basicdata.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.*;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 组织信息实体。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Getter
@Setter
@TableName("production_org")
public class Organization extends BaseEntity {

    /**
     * 组织标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 组织代码。
     */
    private String orgCode;

    /**
     * 组织名称。
     */
    private String orgName;

    /**
     * 上级组织标识快照。
     */
    private Long parentOrgId;

    /**
     * 上级组织编码，空值表示根组织。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String parentOrgCode;

    /**
     * 上级组织名称快照。
     */
    private String parentOrgName;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

    /**
     * 组织层级，取值为1至99。
     */
    private Integer orgLevel;

    /**
     * 是否启用，取值为是或否。
     */
    private String enabledFlag;

}
