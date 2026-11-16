package com.hk.system.user.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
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
public class UserFavoritePageDTO extends BaseQueryDTO {

    /**
     * 系统标识。
     */
    @NotNull(message = "系统标识不能为空")
    private Long systemId;

    /**
     * 系统编码快照。
     */
    private String systemCode;

    /**
     * 系统名称快照。
     */
    private String systemName;

    /**
     * 菜单标识。
     */
    @NotNull(message = "菜单标识不能为空")
    private Long menuId;

    /**
     * 菜单名称快照。
     */
    private String menuName;

    /**
     * 页面标识。
     */
    @NotNull(message = "页面标识不能为空")
    private Long pageId;

    /**
     * 页面名称快照。
     */
    private String pageName;

    /**
     * 用户账号快照。
     */
    private String userName;

    /**
     * 用户名称快照。
     */
    private String nickName;

}
