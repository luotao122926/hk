package com.hk.system.service.impl;

import com.hk.common.core.constant.Constants;
import com.hk.system.api.domain.SysUser;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.service.ISysPermissionService;
import com.hk.system.service.ISysRoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Provides role keys used by the frontend and data-scope model.
 */
@Service
public class SysPermissionServiceImpl implements ISysPermissionService {

    @Resource
    private ISysRoleService roleService;

    @Override
    public Set<String> getRolePermission(SysUser user) {
        Set<String> roles = new HashSet<>();
        if (user.isAdmin()) {
            roles.add(Constants.SUPER_ADMIN);
        } else {
            roles.addAll(roleService.selectRolePermissionByUserId(user.getUserId()));
        }
        return roles;
    }

    @Override
    public Map<String, Set<String>> getColumnPermissionScopes(PermissionResource resource) {
        Map<String, Set<String>> scopes = new LinkedHashMap<>();
        for (PermissionResource.SystemResource system : resource.getSystems()) {
            for (PermissionResource.MenuResource menu : system.getMenus()) {
                for (PermissionResource.PageResource page : menu.getPages()) {
                    String key = system.getSystemId() + ":" + menu.getMenuId() + ":" + page.getPageId();
                    Set<String> columnCodes = scopes.computeIfAbsent(key, ignored -> new HashSet<>());
                    page.getColumns().forEach(column -> columnCodes.add(column.getCode()));
                }
            }
        }
        return scopes;
    }
}
