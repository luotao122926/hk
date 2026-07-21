package com.hk.system.domain.vo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** System-menu-page-button permission tree for role editing. */
@Getter
@AllArgsConstructor
public class SysRoleResourceTree {
    private List<SysSystemResourceTreeNode> resources;
    private List<String> checkedKeys;
}
