package com.hk.system.permission.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 角色编辑使用的系统、菜单、页面和按钮权限树。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@AllArgsConstructor
public class RoleResourceTree {

    /**
     * 权限资源节点。
     */
    private List<SystemResourceTreeNode> resources;

    /**
     * 已选中的资源节点标识。
     */
    private List<String> checkedKeys;
}
