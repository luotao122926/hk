package com.hk.system.api.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Complete permission resource tree cached with the authenticated user.
 */
@Getter
@Setter
public class PermissionResource implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<SystemResource> systems = new ArrayList<>();

    @Getter
    @Setter
    public static class SystemResource implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long systemId;
        private String code;
        private String name;
        private List<MenuResource> menus = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class MenuResource implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long menuId;
        private String name;
        private Long parentId;
        private Integer orderNum;
        private String path;
        private String component;
        private String routeName;
        private String icon;
        private List<PageResource> pages = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class PageResource implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long pageId;
        private String name;
        private Long parentId;
        private Integer orderNum;
        private String path;
        private String component;
        private String routeName;
        private String icon;
        private List<BtnResource> btns = new ArrayList<>();
        private List<ColumnResource> columns = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class BtnResource implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long btnId;
        private String name;
        private Integer orderNum;
    }

    @Getter
    @Setter
    public static class ColumnResource implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long columnId;
        private String code;
        private String name;
        private Integer orderNum;
    }
}
