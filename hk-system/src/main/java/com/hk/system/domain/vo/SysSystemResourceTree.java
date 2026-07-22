package com.hk.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class SysSystemResourceTree {
    private List<SysSystemResourceTreeNode> menus;
    private List<String> checkedKeys;
}
