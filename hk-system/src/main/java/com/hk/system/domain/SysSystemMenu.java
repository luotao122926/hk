package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 系统和菜单关联 sys_system_menu
 *
 * @author hk
 */
@Getter
@Setter
public class SysSystemMenu {
    /**
     * 系统ID
     */
    private Long systemId;

    /**
     * 菜单ID
     */
    private Long menuId;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("systemId", getSystemId())
                .append("menuId", getMenuId())
                .toString();
    }
}
