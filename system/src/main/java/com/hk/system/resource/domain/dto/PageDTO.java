package com.hk.system.resource.domain.dto;

import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面新增和修改传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class PageDTO extends BaseQueryDTO {

    /**
     * 系统筛选标识，通过系统菜单关系限定可查询页面。
     */
    private Long systemId;

    /**
     * 所属菜单标识，用于维护菜单页面关系或筛选页面。
     */
    private Long menuId;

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
    @NotBlank(message = "页面名称不能为空")
    private String pageName;

    /**
     * 自定义搜索别名，用于补充业务简称和多音字读音。
     */
    @jakarta.validation.constraints.Size(max = 1000, message = "搜索别名不能超过1000个字符")
    private String searchAliases;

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
     * 页面图标。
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
