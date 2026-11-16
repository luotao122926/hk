package com.hk.common.security.permission.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 登录态中的完整数据权限快照。
 *
 * @author hk
 * @date 2026-11-04 17:50:00
 */
@Getter
@Setter
public class DataScopePermission implements Serializable {

    /**
     * 当前精简条件快照的格式版本，旧格式需要补载或重新登录。
     */
    public static final int CURRENT_FORMAT_VERSION = 4;

    /**
     * 登录时写入的结构格式标识。
     */
    private Integer formatVersion;

    /**
     * 当前用户标识，用于防止跨用户复用快照。
     */
    private Long userId;

    /**
     * 保留部门范围与页面条件的完整授权分支。
     */
    private List<DataScopePermissionBranch> branches = new ArrayList<>();

    /**
     * 已配置规则的错误信息，仅在执行受控查询时拒绝访问。
     */
    private String configurationError;

    /**
     * 设置授权分支，空值按未配置规则处理。
     *
     * @param branches 授权分支集合
     */
    public void setBranches(List<DataScopePermissionBranch> branches) {
        this.branches = branches == null ? new ArrayList<>() : branches;
    }
}
