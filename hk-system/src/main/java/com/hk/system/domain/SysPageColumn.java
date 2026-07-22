package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 系统页面和列关联表 sys_page_column
 */
@Getter
@Setter
public class SysPageColumn implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long systemId;
    private Long menuId;
    private Long pageId;
    private Long columnId;
}
