package com.hk.system.permission.domain;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色与租户关联实体。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
@Getter
@Setter
@TableName(value = "sys_role_tenant", excludeProperty = {"status", "id", "createBy", "createTime", "updateBy", "updateTime", "remark"})
public class RoleTenant extends BaseEntity {

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 租户标识。
     */
    private Long tenantId;
}
