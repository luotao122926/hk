package com.hk.system.permission.domain.vo;

import com.hk.system.api.organization.domain.vo.DeptVO;
import com.hk.system.api.permission.domain.vo.RoleVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色和部门关联 sys_role_dept
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Getter
@Setter
public class RoleDeptVO {

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 关联角色。
     */
    private RoleVO role;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 关联部门。
     */
    private DeptVO dept;
}
