package com.hk.system.domain.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 角色与部门关联请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class RoleDeptDTO {
    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 部门标识。
     */
    private Long deptId;
}
