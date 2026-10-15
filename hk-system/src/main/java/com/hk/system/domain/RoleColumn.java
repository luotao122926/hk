package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色在指定资源上下文中的列显示权限。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
@TableName("sys_role_column")
public class RoleColumn {

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 系统标识。
     */
    private Long systemId;

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 页面列标识。
     */
    private Long columnId;
}
