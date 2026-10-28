package com.hk.system.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜单请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class MenuDTO extends BaseDTO {

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 菜单所属系统上下文，用于维护系统菜单关联。
     */
    private Long systemId;

    /**
     * 当前系统菜单关联的页面标识集合。
     */
    private Long[] pageIds;

    /**
     * 菜单名称。
     */
    private String menuName;

    /**
     * 父菜单标识。
     */
    private Long parentId;

    /**
     * 上级菜单名称快照。
     */
    private String parentMenuName;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 路由地址。
     */
    private String path;

    /**
     * 是否为外链。
     */
    private String isFrame;

    /**
     * 是否缓存。
     */
    private String isCache;

    /**
     * 显示状态。
     */
    private String visible;

    /**
     * 菜单图标。
     */
    private String icon;

    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
