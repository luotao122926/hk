package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * Role-button relation for sys_role_btn.
 */
@Getter
@Setter
public class SysRoleBtn {
    private Long roleId;
    private Long systemId;
    private Long menuId;
    private Long pageId;
    private Long btnId;
}
