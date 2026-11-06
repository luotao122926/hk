package com.hk.system.resource.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 前端路由返回对象。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RouterVO {

    /**
     * 路由名称。
     */
    private String name;

    /**
     * 路由路径。
     */
    private String path;

    /**
     * 是否隐藏路由。
     */
    private boolean hidden;

    /**
     * 重定向地址。
     */
    private String redirect;

    /**
     * 路由组件路径。
     */
    private String component;

    /**
     * 路由默认查询参数。
     */
    private String query;

    /**
     * 是否始终显示根菜单。
     */
    private Boolean alwaysShow;

    /**
     * 路由展示元数据。
     */
    private MetaVO meta;

    /**
     * 子路由集合。
     */
    private List<RouterVO> children;

    public boolean getHidden() {
        return hidden;
    }
}
