package com.hk.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * System-menu-page-button permission tree for role editing.
 */
@Getter
@AllArgsConstructor
public class SysRoleResourceTree {
    private List<SysSystemResourceTreeNode> resources;
    private List<String> checkedKeys;
}
