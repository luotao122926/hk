package com.hk.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class SystemResourceTree {
    private List<SystemResourceTreeNode> menus;
    private List<String> checkedKeys;
}
