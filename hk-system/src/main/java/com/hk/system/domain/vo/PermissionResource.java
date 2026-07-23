package com.hk.system.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Complete display permission resource tree returned to the frontend.
 */
@Getter
@Setter
public class PermissionResource {
    private List<SystemResource> systems = new ArrayList<>();

    @Getter
    @Setter
    public static class SystemResource {
        private Long systemId;
        private String code;
        private String name;
        private List<MenuResource> menus = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class MenuResource {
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
    public static class PageResource {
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
    public static class BtnResource {
        private Long btnId;
        private String name;
        private Integer orderNum;
    }

    @Getter
    @Setter
    public static class ColumnResource {
        private Long columnId;
        private String code;
        private String name;
        private Integer orderNum;
    }
}
