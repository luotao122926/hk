package com.hk.system.permission.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 系统资源树返回对象。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@Getter
@AllArgsConstructor
public class SystemResourceTree {

    /**
     * 菜单资源树。
     */
    private List<SystemResourceTreeNode> menus;

    /**
     * 已选中的资源键集合。
     */
    private List<String> checkedKeys;
}
