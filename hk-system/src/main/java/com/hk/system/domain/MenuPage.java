package com.hk.system.domain;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 菜单和页面关联表 sys_menu_page。
 *
 * @author hk
 * @date 2026-08-21
 */
@Getter
@Setter
public class MenuPage implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 页面标识。
     */
    private Long pageId;
}
