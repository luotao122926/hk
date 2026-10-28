package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色部门数据权限主表实体。
 *
 * @author hk
 * @date 2026-10-14 13:20:00
 */
@Getter
@Setter
@TableName("sys_data_scope")
public class DataScope extends BaseEntity {

    /**
     * 数据权限标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 角色权限编码快照。
     */
    private String roleKey;

    /**
     * 角色名称快照。
     */
    private String roleName;

    /**
     * 权限名称。
     */
    private String scopeName;

    /**
     * 数据范围类型。
     */
    private String dataScope;

    /**
     * 自定义部门标识 JSON 数组。
     */
    private String deptIds;

    /**
     * 自定义部门是否包含下级。
     */
    private Boolean includeChildren;

    /**
     * 启用状态，0 启用、1 停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

}

