package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面信息表 sys_page
 *
 * @author hk
 * @date 2026-08-11 09:38:48
 */
@Getter
@Setter
@TableName("sys_page")
public class Page extends BaseEntity {

    /**
     * 页面标识。
     */
    @TableId(value = "page_id", type = IdType.AUTO)
    private Long pageId;

    /**
     * 父页面标识。
     */
    private Long parentId;

    /**
     * 上级页面名称快照。
     */
    private String parentPageName;

    /**
     * 页面名称。
     */
    @Excel(name = "页面名称")
    @NotBlank(message = "页面名称不能为空")
    private String pageName;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 路由地址。
     */
    @NotBlank(message = "路由地址不能为空")
    private String path;

    /**
     * 组件路径。
     */
    private String component;

    /**
     * 路由查询参数。
     */
    private String query;

    /**
     * 路由名称。
     */
    private String routeName;

    /**
     * 是否为外链。
     */
    private Integer isFrame;

    /**
     * 是否缓存页面。
     */
    private Integer isCache;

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
     * 页面图标。
     */
    private String icon;

}
