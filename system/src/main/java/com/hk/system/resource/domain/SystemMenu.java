package com.hk.system.resource.domain;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 系统和菜单关联 sys_system_menu
 *
 * @author hk
 * @date 2026-10-15 16:50:00
 */
@Getter
@Setter
@TableName(value = "sys_system_menu", excludeProperty = {"status", "id", "createBy", "createTime", "updateBy", "updateTime", "remark"})
public class SystemMenu extends BaseEntity {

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
