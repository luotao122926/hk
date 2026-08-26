package com.hk.system.domain.vo;

import com.hk.system.domain.MenuPage;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜单页面关系响应视图对象。
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Getter
@Setter
public class MenuPageVO extends MenuPage {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 关联菜单。
     */
    private MenuVO menu;

    /**
     * 关联页面。
     */
    private PageVO page;
}
