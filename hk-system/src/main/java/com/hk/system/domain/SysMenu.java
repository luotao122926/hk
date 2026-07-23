package com.hk.system.domain;

import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.ArrayList;
import java.util.List;

/**
 * Menu resource.
 */
@Getter
@Setter
public class SysMenu extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long menuId;
    private Long systemId;

    @NotBlank(message = "Menu name must not be blank")
    @Size(max = 50, message = "Menu name must not exceed 50 characters")
    private String menuName;

    private String parentName;
    private Long parentId;

    @NotNull(message = "Display order must not be null")
    private Integer orderNum;

    @Size(max = 200, message = "Route path must not exceed 200 characters")
    private String path;

    @Size(max = 200, message = "Component path must not exceed 200 characters")
    private String component;

    private String query;
    private String routeName;
    private String isFrame;
    private String isCache;

    @NotBlank(message = "Menu type must not be blank")
    private String menuType;

    private String visible;
    private String status;
    private String icon;
    private List<SysMenu> children = new ArrayList<>();

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("menuId", getMenuId())
                .append("systemId", getSystemId())
                .append("menuName", getMenuName())
                .append("parentId", getParentId())
                .append("orderNum", getOrderNum())
                .append("path", getPath())
                .append("component", getComponent())
                .append("query", getQuery())
                .append("routeName", getRouteName())
                .append("isFrame", getIsFrame())
                .append("isCache", getIsCache())
                .append("menuType", getMenuType())
                .append("visible", getVisible())
                .append("status", getStatus())
                .append("icon", getIcon())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
