package com.hk.system.resource.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面与按钮关联请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class PageBtnDTO extends BaseQueryDTO {

    /**
     * 系统标识。
     */
    private Long systemId;

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 按钮标识。
     */
    private Long btnId;
}
