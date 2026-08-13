package com.hk.system.service;

import com.hk.common.core.model.DataScopeSnapshot;
import com.hk.system.api.domain.SysUser;
import com.hk.system.api.model.PermissionResource;

import java.util.Map;
import java.util.Set;

/**
 * 系统权限计算服务。
 *
 * @author hk
 * @date 2026-08-13 10:10:00
 */
public interface ISysPermissionService {

    /**
     * 获取当前用户的角色权限标识集合。
     *
     * @param user 当前用户
     * @return 角色权限标识集合
     */
    Set<String> getRolePermission(SysUser user);

    /**
     * 获取页面列权限范围。
     *
     * @param resource 当前用户资源权限树
     * @return 页面资源键与列权限编码集合映射
     */
    Map<String, Set<String>> getColumnPermissionScopes(PermissionResource resource);

    /**
     * 根据用户标识计算登录态数据权限快照。
     *
     * @param userId 用户标识
     * @return 数据权限快照
     */
    DataScopeSnapshot resolveDataScopeSnapshot(Long userId);
}
