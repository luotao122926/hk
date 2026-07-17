package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 角色和系统关联 sys_role_system
 *
 * @author hk
 */
@Getter
@Setter
public class SysRoleSystem {
    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 系统ID
     */
    private Long systemId;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("roleId", getRoleId())
                .append("systemId", getSystemId())
                .toString();
    }
}
