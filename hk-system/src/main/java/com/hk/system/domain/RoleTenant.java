package com.hk.system.domain;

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
@TableName("sys_role_tenant")
public class RoleTenant {

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 租户标识。
     */
    private Long tenantId;
}
