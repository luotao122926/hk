package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * Role-page relation for sys_role_page.
 */
@Getter
@Setter
public class SysRolePage {
    private Long roleId;
    private Long pageId;
}
