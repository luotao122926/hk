package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.vo.RoleVO;
import com.hk.system.api.domain.vo.SystemVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色和菜单关联 sys_role_menu
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Getter
@Setter
public class RoleMenuVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 关联角色。
     */
    private RoleVO role;

    /**
     * 关联系统。
     */
    private SystemVO system;

    /**
     * 菜单ID
     */
    private Long menuId;

    /**
     * 关联菜单。
     */
    private MenuVO menu;

}
