package com.hk.system.permission.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色与菜单关联请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class RoleMenuDTO extends BaseQueryDTO {

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 菜单标识。
     */
    private Long menuId;
}
