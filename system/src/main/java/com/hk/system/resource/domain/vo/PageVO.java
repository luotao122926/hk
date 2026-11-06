package com.hk.system.resource.domain.vo;

import com.hk.system.resource.domain.Page;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面详情视图对象。
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Getter
@Setter
public class PageVO extends Page {

    /**
     * 所属菜单标识。
     */
    private Long menuId;

    /**
     * 所属菜单。
     */
    private MenuVO menu;

    /**
     * 上级页面。
     */
    private PageVO parent;
}
