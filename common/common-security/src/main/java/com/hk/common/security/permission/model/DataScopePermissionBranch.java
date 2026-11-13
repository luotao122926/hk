package com.hk.common.security.permission.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 登录态中的单条授权分支，部门范围与当前页面条件在分支内组合。
 *
 * @author hk
 * @date 2026-11-04 17:50:00
 */
@Getter
@Setter
public class DataScopePermissionBranch implements Serializable {

    /**
     * 来源角色标识，用于追踪规则归属。
     */
    private Long roleId;

    /**
     * 是否允许访问全部部门数据。
     */
    private boolean allData;

    /**
     * 是否仅允许访问当前用户的数据。
     */
    private boolean selfData;

    /**
     * 登录时已经展开的有效部门标识集合。
     */
    private Set<Long> deptIds = new LinkedHashSet<>();

    /**
     * 按页面索引的字段条件，页面标识不再重复存储在条件中。
     */
    private Map<Long, List<DataPermissionConditionSnapshot>> pageConditions = new LinkedHashMap<>();

    /**
     * 设置已展开的部门范围。
     *
     * @param deptIds 部门标识集合
     */
    public void setDeptIds(Set<Long> deptIds) {
        this.deptIds = deptIds == null ? new LinkedHashSet<>() : deptIds;
    }

    /**
     * 设置按页面索引的字段条件。
     *
     * @param pageConditions 页面标识与字段条件的映射
     */
    public void setPageConditions(Map<Long, List<DataPermissionConditionSnapshot>> pageConditions) {
        this.pageConditions = pageConditions == null ? new LinkedHashMap<>() : pageConditions;
    }

    /**
     * 读取当前页面条件，不复制分支，也不修改登录快照。
     *
     * @param pageId 当前页面标识
     * @return 当前页面条件，未指定或未配置时为空集合
     */
    public List<DataPermissionConditionSnapshot> getConditions(Long pageId) {
        return pageId == null ? List.of() : pageConditions.getOrDefault(pageId, List.of());
    }
}
