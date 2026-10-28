package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 菜单资源表 sys_menu。
 *
 * @author hk
 * @date 2026-08-11 09:38:48
 */
@Getter
@Setter
@TableName("sys_menu")
public class Menu extends BaseEntity {

    /**
     * 菜单标识。
     */
    @TableId(value = "menu_id", type = IdType.AUTO)
    private Long menuId;

    /**
     * 菜单名称。
     */
    @NotBlank(message = "Menu name must not be blank")
    @Size(max = 50, message = "Menu name must not exceed 50 characters")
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
    @NotNull(message = "Display order must not be null")
    private Integer orderNum;

    /**
     * 路由地址。
     */
    @Size(max = 200, message = "Route path must not exceed 200 characters")
    private String path;

    /**
     * 是否为外链。
     */
    private String isFrame;

    /**
     * 是否缓存页面。
     */
    private String isCache;

    /**
     * 显示状态。
     */
    private String visible;

    /**
     * 启用状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

    /**
     * 权限标识。
     */
    private String perms;

    /**
     * 菜单图标。
     */
    private String icon;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("menuId", getMenuId())
                .append("menuName", getMenuName())
                .append("parentId", getParentId())
                .append("orderNum", getOrderNum())
                .append("path", getPath())
                .append("isFrame", getIsFrame())
                .append("isCache", getIsCache())
                .append("visible", getVisible())
                .append("status", getStatus())
                .append("perms", getPerms())
                .append("icon", getIcon())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }

}
