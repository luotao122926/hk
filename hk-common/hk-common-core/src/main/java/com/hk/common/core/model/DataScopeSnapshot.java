package com.hk.common.core.model;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 系统数据源计算完成的数据权限快照。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
public class DataScopeSnapshot implements Serializable {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 是否允许访问全部业务数据。
     */
    private boolean allData;

    /**
     * 是否允许访问当前用户自己的业务数据。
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
     * 判断是否允许访问全部业务数据。
     *
     * @return 允许访问全部数据时返回 true
     */
    public boolean isAllData() {
        return allData;
    }

    /**
     * 设置是否允许访问全部业务数据。
     *
     * @param allData 是否允许访问全部业务数据
     */
    public void setAllData(boolean allData) {
        this.allData = allData;
    }

    /**
     * 判断是否允许访问当前用户自己的业务数据。
     *
     * @return 允许访问自己的数据时返回 true
     */
    public boolean isSelfData() {
        return selfData;
    }

    /**
     * 设置是否允许访问当前用户自己的业务数据。
     *
     * @param selfData 是否允许访问自己的业务数据
     */
    public void setSelfData(boolean selfData) {
        this.selfData = selfData;
    }

    /**
     * 获取当前用户标识。
     *
     * @return 当前用户标识
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置当前用户标识。
     *
     * @param userId 当前用户标识
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取允许访问的部门标识集合。
     *
     * @return 部门标识集合
     */
    public Set<Long> getDeptIds() {
        return deptIds;
    }

    /**
     * 设置允许访问的部门标识集合。
     *
     * @param deptIds 部门标识集合
     */
    public void setDeptIds(Set<Long> deptIds) {
        this.deptIds = deptIds == null ? new LinkedHashSet<>() : deptIds;
    }
}
