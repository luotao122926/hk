package com.hk.system.permission.domain;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 角色和菜单关联 sys_role_menu
 *
 * @author hk
 * @date 2026-10-15 16:50:00
 */
@Getter
@Setter
@TableName(value = "sys_role_menu", excludeProperty = {"status", "id", "createBy", "createTime", "updateBy", "updateTime", "remark"})
public class RoleMenu extends BaseEntity {

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 系统标识。
     */
    private Long systemId;

    /**
     * 菜单ID
     */
    private Long menuId;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("roleId", getRoleId())
                .append("systemId", getSystemId())
                .append("menuId", getMenuId())
                .toString();
    }
}
