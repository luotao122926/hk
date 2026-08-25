package com.hk.system.api.domain.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色在系统、菜单和页面上下文中的资源授权数据传输对象。
 *
 * @author hk
 * @date 2026-08-25 16:40:00
 */
@Getter
@Setter
public class RoleResourceGrantDTO implements Serializable {
    private static final long serialVersionUID = 1L;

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
     * 按钮标识集合。
     */
    private List<Long> btnIds = new ArrayList<>();

    /**
     * 列标识集合。
     */
    private List<Long> columnIds = new ArrayList<>();
}
