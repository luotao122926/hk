package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 角色和系统关联 sys_role_system
 *
 * @author hk
 * @date 2026-10-15 16:50:00
 */
@Getter
@Setter
@TableName("sys_role_system")
public class RoleSystem {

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
