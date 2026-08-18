package com.hk.system.domain.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 菜单请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class MenuDTO {

    /**
     * 备注信息。
     */
    private String remark;

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 菜单所属系统上下文，用于维护系统菜单关联。
     */
    private Long systemId;

    /**
     * 菜单名称。
     */
    private String menuName;

    /**
     * 父菜单标识。
     */
    private Long parentId;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 路由地址。
     */
    private String path;

    /**
     * 组件路径。
     */
    private String component;

    /**
     * 路由查询参数。
     */
    private String query;

    /**
     * 路由名称。
     */
    private String routeName;

    /**
     * 是否为外链。
     */
    private String isFrame;

    /**
     * 是否缓存。
     */
    private String isCache;

    /**
     * 菜单类型。
     */
    private String menuType;

    /**
     * 显示状态。
     */
    private String visible;

    /**
     * 菜单状态。
     */
    private String status;

    /**
     * 菜单图标。
     */
    private String icon;
}
