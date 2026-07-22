package com.hk.system.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Resource node used by the system module permission tree.
 */
@Getter
@Setter
public class SysSystemResourceTreeNode {
    private String id;
    private String label;
    private String menuType;
    private boolean disabled;

    private List<SysSystemResourceTreeNode> children = new ArrayList<>();

    public SysSystemResourceTreeNode(String id, String label, String menuType, boolean disabled) {
        this.id = id;
        this.label = label;
        this.menuType = menuType;
        this.disabled = disabled;
    }
}
