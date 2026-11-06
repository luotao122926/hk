package com.hk.system.resource.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜单与页面关联请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class MenuPageDTO extends BaseQueryDTO {

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 页面标识。
     */
    private Long pageId;
}
