package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户页面收藏请求对象。
 *
 * @author hk
 * @date 2026-08-24 00:00:00
 */
@Getter
@Setter
public class UserFavoritePageDTO extends BaseDTO {

    /**
     * 系统标识。
     */
    @NotNull(message = "系统标识不能为空")
    private Long systemId;

    /**
     * 菜单标识。
     */
    @NotNull(message = "菜单标识不能为空")
    private Long menuId;

    /**
     * 页面标识。
     */
    @NotNull(message = "页面标识不能为空")
    private Long pageId;
}
