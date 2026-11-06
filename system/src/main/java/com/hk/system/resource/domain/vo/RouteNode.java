package com.hk.system.resource.domain.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 菜单与页面组合后的路由节点。
 *
 * @author hk
 * @date 2026-08-19 11:42:03
 */
@Getter
@Setter
public class RouteNode {

    /**
     * 路由节点标识。
     */
    private Long nodeId;

    /**
     * 父路由节点标识。
     */
    private Long parentId;

    /**
     * 路由显示名称。
     */
    private String title;

    /**
     * 路由地址。
     */
    private String path;

    /**
     * 页面组件路径。
     */
    private String component;

    /**
     * 页面路由查询参数。
     */
    private String query;

    /**
     * 页面路由名称。
     */
    private String routeName;

    /**
     * 是否为外链。
     */
    private String isFrame;

    /**
     * 是否缓存页面。
     */
    private String isCache;

    /**
     * 路由节点类型。
     */
    private String nodeType;

    /**
     * 显示状态。
     */
    private String visible;

    /**
     * 图标标识。
     */
    private String icon;

    /**
     * 显示顺序。
     */
    private Integer orderNum;
}
