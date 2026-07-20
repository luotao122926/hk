package com.hk.system.domain;

import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/** 系统页面和按钮关联表 sys_page_btn */
@Getter
@Setter
public class SysPageBtn implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long systemId;
    private Long menuId;
    private Long pageId;
    private Long btnId;
}
