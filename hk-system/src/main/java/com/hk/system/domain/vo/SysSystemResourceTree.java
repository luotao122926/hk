package com.hk.system.domain.vo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SysSystemResourceTree {
    private List<SysSystemResourceTreeNode> menus;
    private List<String> checkedKeys;
}
