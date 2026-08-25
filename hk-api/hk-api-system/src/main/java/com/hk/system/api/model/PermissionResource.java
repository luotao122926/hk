package com.hk.system.api.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Complete permission resource tree cached with the authenticated user.
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
@Getter
@Setter
public class PermissionResource implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Systems visible to the authenticated user.
     */
    private List<SystemResource> systems = new ArrayList<>();

    /**
     * System-level permission resource.
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class SystemResource implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * System identifier.
         */
        private Long systemId;
        /**
         * System code.
         */
        private String code;
        /**
         * System display name.
         */
        private String name;
        /**
         * System type.
         */
        private String systemType;
        /**
         * System icon identifier.
         */
        private String icon;
        /**
         * System entry route.
         */
        private String path;
        /**
         * System display order.
         */
        private Integer orderNum;
        /**
         * Menus available in this system.
         */
        private List<MenuResource> menus = new ArrayList<>();
    }

    /**
     * Menu-level permission resource.
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class MenuResource implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * Menu identifier.
         */
        private Long menuId;
        /**
         * Menu display name.
         */
        private String name;
        /**
         * Parent menu identifier.
         */
        private Long parentId;
        /**
         * Menu display order.
         */
        private Integer orderNum;
        /**
         * Menu route path.
         */
        private String path;
        /**
         * Menu icon identifier.
         */
        private String icon;
        /**
         * Pages available below this menu.
         */
        private List<PageResource> pages = new ArrayList<>();

        /**
         * 子菜单资源。
         */
        private List<MenuResource> children = new ArrayList<>();
    }

    /**
     * Page-level permission resource.
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class PageResource implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * Page identifier.
         */
        private Long pageId;
        /**
         * Page display name.
         */
        private String name;
        /**
         * Parent page identifier.
         */
        private Long parentId;
        /**
         * Page display order.
         */
        private Integer orderNum;
        /**
         * Page route path.
         */
        private String path;
        /**
         * Page component name.
         */
        private String component;
        /**
         * Page route name.
         */
        private String routeName;
        /**
         * Page icon identifier.
         */
        private String icon;

        /**
         * 页面是否已配置列权限定义。
         */
        private boolean columnPermissionConfigured;

        /**
         * Buttons visible on this page.
         */
        private List<BtnResource> btns = new ArrayList<>();
        /**
         * Columns visible on this page.
         */
        private List<ColumnResource> columns = new ArrayList<>();

        /**
         * 子页面资源。
         */
        private List<PageResource> children = new ArrayList<>();
    }

    /**
     * Button-level permission resource.
     *
     * @author hk
     * @date 2026-07-23 16:00:00
     */
    @Getter
    @Setter
    public static class BtnResource implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * Button identifier.
         */
        private Long btnId;
        /**
         * Button display name.
         */
        private String name;
        /**
         * Button display order.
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
         * 页面列枚举缓存键或 API 网关相对路径。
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
