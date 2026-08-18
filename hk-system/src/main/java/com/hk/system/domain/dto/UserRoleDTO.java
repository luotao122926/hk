package com.hk.system.domain.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户与角色关联请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class UserRoleDTO {
    /**
     * 用户标识。
     */
    private Long userId;

    /**
     * 角色标识。
     */
    private Long roleId;
}
