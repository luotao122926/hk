package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * Flat query row used only while assembling the nested permission resource.
 */
@Getter
@Setter
public class PermissionResourceRow {
    private Long systemId;
    private String systemCode;
    private String systemName;
    private Long menuId;
    private String menuName;
    private Long menuParentId;
    private Integer menuOrderNum;
    private String menuPath;
    private String menuComponent;
    private String menuRouteName;
    private String menuIcon;
    private Long pageId;
    private String pageName;
    private Long pageParentId;
    private Integer pageOrderNum;
    private String pagePath;
    private String pageComponent;
    private String pageRouteName;
    private String pageIcon;
    private Long btnId;
    private String btnName;
    private Integer btnOrderNum;
    private Long columnId;
    private String columnCode;
    private String columnName;
    private Integer columnOrderNum;
}
