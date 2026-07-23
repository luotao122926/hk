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
    /** System identifier. */
    private Long systemId;
    /** System code. */
    private String systemCode;
    /** System display name. */
    private String systemName;
    /** System type. */
    private String systemType;
    /** System icon identifier. */
    private String systemIcon;
    /** System entry route. */
    private String systemPath;
    /** System display order. */
    private Integer systemOrderNum;
    /** Menu identifier. */
    private Long menuId;
    /** Menu display name. */
    private String menuName;
    /** Parent menu identifier. */
    private Long menuParentId;
    /** Menu display order. */
    private Integer menuOrderNum;
    /** Menu route path. */
    private String menuPath;
    /** Menu component name. */
    private String menuComponent;
    /** Menu route name. */
    private String menuRouteName;
    /** Menu icon identifier. */
    private String menuIcon;
    /** Page identifier. */
    private Long pageId;
    /** Page display name. */
    private String pageName;
    /** Parent page identifier. */
    private Long pageParentId;
    /** Page display order. */
    private Integer pageOrderNum;
    /** Page route path. */
    private String pagePath;
    /** Page component name. */
    private String pageComponent;
    /** Page route name. */
    private String pageRouteName;
    /** Page icon identifier. */
    private String pageIcon;
    /** Button identifier. */
    private Long btnId;
    /** Button display name. */
    private String btnName;
    /** Button display order. */
    private Integer btnOrderNum;
    /** Column identifier. */
    private Long columnId;
    /** Column business code. */
    private String columnCode;
    /** Column display name. */
    private String columnName;
    /** Column display order. */
    private Integer columnOrderNum;
}
