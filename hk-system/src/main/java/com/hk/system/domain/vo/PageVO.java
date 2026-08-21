package com.hk.system.domain.vo;

import com.hk.system.domain.Page;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面详情视图对象。
 *
 * @author hk
 * @date 2026-08-10
 */
@Getter
@Setter
public class PageVO extends Page {
    private static final long serialVersionUID = 1L;

    /**
     * 所属系统标识。
     */
    private Long systemId;

    /**
     * 所属菜单标识。
     */
    private Long menuId;
}
