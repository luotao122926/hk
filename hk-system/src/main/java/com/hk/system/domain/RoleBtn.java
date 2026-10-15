package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色与按钮关联关系，对应 sys_role_btn 表。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
@TableName("sys_role_btn")
public class RoleBtn {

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
     * 按钮标识。
     */
    private Long btnId;
}
