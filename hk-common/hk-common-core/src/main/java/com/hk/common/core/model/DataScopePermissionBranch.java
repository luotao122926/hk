package com.hk.common.core.model;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 登录态中的单条数据权限授权分支。
 *
 * @author hk
 * @date 2026-10-14 12:00:00
 */
public class DataScopePermissionBranch implements Serializable {

    /**
     * 页面标识；空值表示默认部门范围。
     */
    private Long pageId;

    /**
     * 角色标识，用于同角色具体规则覆盖默认规则。
     */
    private Long roleId;

    /**
     * 是否允许访问全部部门数据。
     */
    private boolean allData;

    /**
     * 是否只允许访问当前用户数据。
     */
    private boolean selfData;

    /**
     * 当前用户标识。
     */
    private Long userId;

    /**
     * 允许访问的部门标识集合。
     */
    private Set<Long> deptIds = new LinkedHashSet<>();

    /**
     * 字段值过滤条件。
     */
    private List<DataPermissionConditionSnapshot> conditions = new ArrayList<>();

    /**
     * 获取页面标识。
     *
     * @return 页面标识
     */
    public Long getPageId() {
        return pageId;
    }

    /**
     * 获取角色标识。
     *
     * @return 角色标识
     */
    public Long getRoleId() {
        return roleId;
    }

    /**
     * 设置角色标识。
     *
     * @param roleId 角色标识
     */
    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    /**
     * 设置部门标识集合。
     *
     * @param deptIds 部门标识集合
     */
    public void setDeptIds(Set<Long> deptIds) {
        this.deptIds = deptIds == null ? new LinkedHashSet<>() : deptIds;
    }

    /**
     * 设置字段过滤条件。
     *
     * @param conditions 字段过滤条件
     */
    public void setConditions(List<DataPermissionConditionSnapshot> conditions) {
        this.conditions = conditions == null ? new ArrayList<>() : conditions;
    }

    /**
     * 设置页面标识。
     *
     * @param pageId 页面标识
     */
    public void setPageId(Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 判断是否为全部数据范围。
     *
     * @return 全部数据范围返回 true
     */
    public boolean isAllData() {
        return allData;
    }

    /**
     * 设置是否为全部数据范围。
     *
     * @param allData 是否为全部数据范围
     */
    public void setAllData(boolean allData) {
        this.allData = allData;
    }

    /**
     * 判断是否为本人数据范围。
     *
     * @return 本人数据范围返回 true
     */
    public boolean isSelfData() {
        return selfData;
    }

    /**
     * 设置是否为本人数据范围。
     *
     * @param selfData 是否为本人数据范围
     */
    public void setSelfData(boolean selfData) {
        this.selfData = selfData;
    }

    /**
     * 获取用户标识。
     *
     * @return 用户标识
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置用户标识。
     *
     * @param userId 用户标识
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取部门标识集合。
     *
     * @return 部门标识集合
     */
    public Set<Long> getDeptIds() {
        return deptIds;
    }

    /**
     * 获取字段过滤条件集合。
     *
     * @return 字段过滤条件集合
     */
    public List<DataPermissionConditionSnapshot> getConditions() {
        return conditions;
    }
}
