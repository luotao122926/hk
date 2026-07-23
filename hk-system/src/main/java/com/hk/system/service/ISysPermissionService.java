package com.hk.system.service;

import com.hk.system.api.domain.SysUser;
import com.hk.system.api.model.PermissionResource;

import java.util.Map;
import java.util.Set;

/**
 * Provides role information for authenticated users.
 */
public interface ISysPermissionService {
    Set<String> getRolePermission(SysUser user);

    Map<String, Set<String>> getColumnPermissionScopes(PermissionResource resource);
}
