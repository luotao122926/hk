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
     * 当前按主规则存储完整分支的快照格式，旧的按页面拆分格式不可直接复用。
     */
    public static final int CURRENT_FORMAT_VERSION = 2;

    /**
     * 登录时写入的结构格式标识，旧登录缓存缺失此值时需要重新登录。
     */
    private Integer formatVersion;

    /**
     * 当前用户标识。
     */
    private Long userId;

    /**
     * 角色数据权限授权分支。
     */
    private List<DataScopePermissionBranch> branches = new ArrayList<>();

    /**
     * 已配置规则的校验错误；页面权限仍可加载，执行数据权限查询时拒绝访问。
     */
    private String configurationError;

    /**
     * 获取规则配置错误。
     *
     * @return 错误原因，正常或未配置规则时为空
     */
    public String getConfigurationError() {
        return configurationError;
    }

    /**
     * 设置规则配置错误。
     *
     * @param configurationError 错误原因
     */
    public void setConfigurationError(String configurationError) {
        this.configurationError = configurationError;
    }

    /**
     * 获取快照结构格式。
     *
     * @return 快照结构格式
     */
    public Integer getFormatVersion() {
        return formatVersion;
    }

    /**
     * 设置登录时生成的快照结构格式。
     *
     * @param formatVersion 快照结构格式
     */
    public void setFormatVersion(Integer formatVersion) {
        this.formatVersion = formatVersion;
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
