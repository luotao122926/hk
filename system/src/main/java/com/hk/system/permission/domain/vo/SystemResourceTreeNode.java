package com.hk.system.permission.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统模块权限树资源节点。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class SystemResourceTreeNode {

    /**
     * 节点标识。
     */
    private String id;

    /**
     * 节点显示名称。
     */
    private String label;

    /**
     * 菜单类型。
     */
    private String menuType;

    /**
     * 是否禁用节点。
     */
    private boolean disabled;

    /**
     * 子资源节点。
     */
    private List<SystemResourceTreeNode> children = new ArrayList<>();

    /**
     * 创建系统权限树资源节点。
     *
     * @param id       节点标识
     * @param label    节点显示名称
     * @param menuType 菜单类型
     * @param disabled 是否禁用节点
     */
    public SystemResourceTreeNode(String id, String label, String menuType, boolean disabled) {
        this.id = id;
        this.label = label;
        this.menuType = menuType;
        this.disabled = disabled;
    }
}
