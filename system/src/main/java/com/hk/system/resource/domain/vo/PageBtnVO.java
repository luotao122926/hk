package com.hk.system.resource.domain.vo;

import com.hk.system.api.resource.domain.vo.SystemVO;
import com.hk.system.resource.domain.PageBtn;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面按钮关系视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class PageBtnVO extends PageBtn {

    /**
     * 关联系统。
     */
    private SystemVO system;

    /**
     * 关联菜单。
     */
    private MenuVO menu;

    /**
     * 关联页面。
     */
    private PageVO page;

    /**
     * 关联按钮。
     */
    private BtnVO button;
}
