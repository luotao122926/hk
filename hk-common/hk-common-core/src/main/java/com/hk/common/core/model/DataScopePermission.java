package com.hk.common.core.model;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 登录态中的完整数据权限快照。
 *
 * @author hk
 * @date 2026-10-14 12:00:00
 */
public class DataScopePermission implements Serializable {

    /**
     * 当前用户标识。
     */
    private Long userId;

    /**
     * 角色数据权限授权分支。
     */
    private List<DataScopePermissionBranch> branches = new ArrayList<>();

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
     * 获取授权分支集合。
     *
     * @return 授权分支集合
     */
    public List<DataScopePermissionBranch> getBranches() {
        return branches;
    }

    /**
     * 设置授权分支集合。
     *
     * @param branches 授权分支集合
     */
    public void setBranches(List<DataScopePermissionBranch> branches) {
        this.branches = branches == null ? new ArrayList<>() : branches;
    }
}
