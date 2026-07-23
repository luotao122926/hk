package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 角色和菜单关联 sys_role_menu
 *
 * @author hk
 */
@Getter
@Setter
public class SysRoleMenu {
    /**
     * 角色ID
     */
    private Long roleId;

    private Long systemId;

    /**
     * 菜单ID
     */
    private Long menuId;

    /**
     * 菜单权限字符
     */

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("roleId", getRoleId())
                .append("systemId", getSystemId())
                .append("menuId", getMenuId())
                .toString();
    }
}
