package com.hk.system.service;

import com.hk.system.api.domain.SysUser;

import java.util.Set;
import java.util.Map;

/**
 * Provides role information for authenticated users.
 */
public interface ISysPermissionService {
    Set<String> getRolePermission(SysUser user);

    Map<String, Set<String>> getColumnPermissionScopes(SysUser user);
}
