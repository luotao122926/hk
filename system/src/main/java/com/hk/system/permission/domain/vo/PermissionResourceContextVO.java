package com.hk.system.permission.domain.vo;

import com.hk.common.security.permission.model.PermissionResource;
import lombok.Getter;
import lombok.Setter;

/**
 * 已通过授权校验的资源查询投影，保留资源挂载上下文并直接复用登录资源模型。
 * 每行仅承载菜单、页面、按钮或列中的一种资源。
 *
 * @author hk
 * @date 2026-11-06 10:11:50
 */
@Getter
@Setter
public class PermissionResourceContextVO {

    /**
     * 资源所属的有效系统标识。
     */
    private Long systemId;

    /**
     * 资源挂载的有效菜单标识。
     */
    private Long menuId;

    /**
     * 按钮或列所属的有效页面标识。
     */
    private Long pageId;

    /**
     * 当前上下文的菜单资源。
     */
    private PermissionResource.MenuResource menu;

    /**
     * 当前上下文的页面资源，包含独立于用户列授权的列配置标志。
     */
    private PermissionResource.PageResource page;

    /**
     * 当前上下文已授权的按钮资源。
     */
    private PermissionResource.BtnResource btn;

    /**
     * 当前上下文已授权的列资源。
     */
    private PermissionResource.ColumnResource column;
}
