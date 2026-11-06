package com.hk.system.resource.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.organization.domain.Dept;
import com.hk.system.resource.domain.Menu;

import java.io.Serializable;
import java.util.List;

/**
 * Treeselect 树结构实体类
 *
 * @author hk
 */
public class TreeSelect implements Serializable {

    /**
     * 节点ID
     */
    private Long id;

    /**
     * 节点名称
     */
    private String label;

    /**
     * 节点是否禁用
     */
    private boolean disabled = false;

    /**
     * 菜单类型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String menuType;

    /**
     * 子节点
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<TreeSelect> children;

    public TreeSelect() {
    }

    public TreeSelect(Dept dept) {
        this.id = dept.getId();
        this.label = dept.getDeptName();
        this.disabled = StringUtils.equals(CommonStatus.DISABLED.getCode(), dept.getStatus());
    }

    public TreeSelect(Menu menu) {
        this.id = menu.getId();
        this.label = menu.getMenuName();
        this.menuType = UserConstants.TYPE_DIR;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    public String getMenuType() {
        return menuType;
    }

    public void setMenuType(String menuType) {
        this.menuType = menuType;
    }

    public List<TreeSelect> getChildren() {
        return children;
    }

    public void setChildren(List<TreeSelect> children) {
        this.children = children;
    }
}
