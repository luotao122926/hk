package com.hk.system.domain;

import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/** 系统菜单和页面关联表 sys_menu_page */
@Getter
@Setter
public class SysMenuPage implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long systemId;
    private Long menuId;
    private Long pageId;
}
