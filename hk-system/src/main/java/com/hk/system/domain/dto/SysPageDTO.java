package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 页面新增和修改传输对象。
 *
 * @author hk
 * @date 2026-08-10
 */
@Getter
@Setter
public class SysPageDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 所属系统标识，仅用于维护系统、菜单和页面关联关系。
     */
    private Long systemId;

    /**
     * 所属菜单标识，仅用于维护系统、菜单和页面关联关系。
     */
    private Long menuId;

    /**
     * 父页面标识。
     */
    private Long parentId;

    /**
     * 页面名称。
     */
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
    private String status;

    /**
     * 页面图标。
     */
    private String icon;

    /**
     * 创建者。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    private Date createTime;

    /**
     * 更新者。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    private Date updateTime;

    /**
     * 备注。
     */
    private String remark;
}
