package com.hk.system.api.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 登录用户缓存的完整权限资源树。
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
@Getter
@Setter
public class PermissionResource implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 登录用户可见的系统资源。
     */
    private List<SystemResource> systems = new ArrayList<>();

    /**
     * 系统级权限资源。
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class SystemResource implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 系统标识。
         */
        private Long systemId;

        /**
         * 系统编码。
         */
        private String code;

        /**
         * 系统显示名称。
         */
        private String name;

        /**
         * 系统类型。
         */
        private String systemType;

        /**
         * 系统图标标识。
         */
        private String icon;

        /**
         * 系统入口路由。
         */
        private String path;

        /**
         * 系统显示顺序。
         */
        private Integer orderNum;

        /**
         * 系统下可用的菜单资源。
         */
        private List<MenuResource> menus = new ArrayList<>();
    }

    /**
     * 菜单级权限资源。
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class MenuResource implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 菜单标识。
         */
        private Long menuId;

        /**
         * 菜单显示名称。
         */
        private String name;

        /**
         * 父菜单标识。
         */
        private Long parentId;

        /**
         * 菜单显示顺序。
         */
        private Integer orderNum;

        /**
         * 菜单路由路径。
         */
        private String path;

        /**
         * 菜单图标标识。
         */
        private String icon;

        /**
         * 菜单下可用的页面资源。
         */
        private List<PageResource> pages = new ArrayList<>();

        /**
         * 子菜单资源。
         */
        private List<MenuResource> children = new ArrayList<>();
    }

    /**
     * 页面级权限资源。
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class PageResource implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 页面标识。
         */
        private Long pageId;

        /**
         * 页面显示名称。
         */
        private String name;

        /**
         * 父页面标识。
         */
        private Long parentId;

        /**
         * 页面显示顺序。
         */
        private Integer orderNum;

        /**
         * 页面路由路径。
         */
        private String path;

        /**
         * 页面组件名称。
         */
        private String component;

        /**
         * 页面路由名称。
         */
        private String routeName;

        /**
         * 页面图标标识。
         */
        private String icon;

        /**
         * 页面是否已配置列权限定义。
         */
        private boolean columnPermissionConfigured;

        /**
         * 页面上可见的按钮资源。
         */
        private List<BtnResource> btns = new ArrayList<>();

        /**
         * 页面上可见的列资源。
         */
        private List<ColumnResource> columns = new ArrayList<>();

        /**
         * 子页面资源。
         */
        private List<PageResource> children = new ArrayList<>();
    }

    /**
     * 按钮级权限资源。
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class BtnResource implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 按钮标识。
         */
        private Long btnId;

        /**
         * 按钮显示名称。
         */
        private String name;

        /**
         * 按钮显示顺序。
         */
        private Integer orderNum;
    }

    /**
     * 页面列权限资源。
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class ColumnResource implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 页面列标识。
         */
        private Long columnId;

        /**
         * 父列节点标识，顶层节点为0。
         */
        private Long parentId;

        /**
         * 页面列业务编码。
         */
        private String code;

        /**
         * 页面列显示名称。
         */
        private String name;

        /**
         * 页面列数据类型。
         */
        private String dataType;

        /**
         * 页面列枚举缓存键、静态选项数组或 API 网关相对路径。
         */
        private String dataSource;

        /**
         * 页面列 API 数据来源参数配置。
         */
        private String dataSourceParams;

        /**
         * 页面列显示顺序。
         */
        private Integer orderNum;
    }
}
