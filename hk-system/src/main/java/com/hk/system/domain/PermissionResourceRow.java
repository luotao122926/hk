package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * Flat query row used only while assembling the nested permission resource.
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
@Getter
@Setter
public class PermissionResourceRow {
    /**
     * System identifier.
     */
    private Long systemId;
    /**
     * System code.
     */
    private String systemCode;
    /**
     * System display name.
     */
    private String systemName;
    /**
     * System type.
     */
    private String systemType;
    /**
     * System icon identifier.
     */
    private String systemIcon;
    /**
     * System entry route.
     */
    private String systemPath;
    /**
     * System display order.
     */
    private Integer systemOrderNum;
    /**
     * Menu identifier.
     */
    private Long menuId;
    /**
     * Menu display name.
     */
    private String menuName;
    /**
     * Parent menu identifier.
     */
    private Long menuParentId;
    /**
     * Menu display order.
     */
    private Integer menuOrderNum;
    /**
     * Menu route path.
     */
    private String menuPath;
    /**
     * Menu icon identifier.
     */
    private String menuIcon;
    /**
     * Page identifier.
     */
    private Long pageId;
    /**
     * Page display name.
     */
    private String pageName;
    /**
     * Parent page identifier.
     */
    private Long pageParentId;
    /**
     * Page display order.
     */
    private Integer pageOrderNum;
    /**
     * Page route path.
     */
    private String pagePath;
    /**
     * Page component name.
     */
    private String pageComponent;
    /**
     * Page route name.
     */
    private String pageRouteName;
    /**
     * Page icon identifier.
     */
    private String pageIcon;

    /**
     * 页面是否已配置列权限定义。
     */
    private Boolean columnPermissionConfigured;

    /**
     * Button identifier.
     */
    private Long btnId;
    /**
     * Button display name.
     */
    private String btnName;
    /**
     * Button display order.
     */
    private Integer btnOrderNum;
    /**
     * Column identifier.
     */
    private Long columnId;
    /**
     * 父列节点标识，顶层节点为0。
     */
    private Long columnParentId;
    /**
     * Column business code.
     */
    private String columnCode;
    /**
     * Column display name.
     */
    private String columnName;
    /**
     * 页面列数据类型。
     */
    private String columnDataType;
    /**
     * 页面列枚举缓存键或 API 网关相对路径。
     */
    private String columnDataSource;
    /**
     * 页面列 API 数据来源参数配置。
     */
    private String columnDataSourceParams;
    /**
     * Column display order.
     */
    private Integer columnOrderNum;
}
