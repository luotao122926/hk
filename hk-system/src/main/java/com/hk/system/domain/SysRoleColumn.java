package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * Contextual role column display permission.
 */
@Getter
@Setter
public class SysRoleColumn {
    private Long roleId;
    private Long systemId;
    private Long menuId;
    private Long pageId;
    private Long columnId;
}
