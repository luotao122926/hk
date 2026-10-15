package com.hk.system.service.impl;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.model.DataScopePermission;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.domain.User;
import com.hk.system.service.IPermissionService;
import com.hk.system.service.IRoleService;
import com.hk.system.service.IDataScopeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 系统权限计算服务实现。
 *
 * @author hk
 * @date 2026-08-13 10:10:00
 */
@Service
public class PermissionServiceImpl implements IPermissionService {

    /**
     * 角色服务。
     */
    @Resource
    private IRoleService roleService;

    @Resource
    private IDataScopeService dataScopeService;

    @Override
    public Set<String> getRolePermission(User user) {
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
                collectColumnPermissionScopes(scopes, system.getSystemId(), menu);
            }
        }
        return scopes;
    }

    /**
     * 递归收集菜单及其子菜单下的列权限。
     *
     * @param scopes   列权限范围
     * @param systemId 系统标识
     * @param menu     菜单资源
     */
    private void collectColumnPermissionScopes(Map<String, Set<String>> scopes, Long systemId,
                                               PermissionResource.MenuResource menu) {
        if (menu == null) {
            return;
        }
        if (menu.getPages() != null) {
            for (PermissionResource.PageResource page : menu.getPages()) {
                collectPageColumnPermissionScopes(scopes, systemId, menu.getMenuId(), page);
            }
        }
        if (menu.getChildren() != null) {
            for (PermissionResource.MenuResource child : menu.getChildren()) {
                collectColumnPermissionScopes(scopes, systemId, child);
            }
        }
    }

    /**
     * 递归收集页面及其子页面的列权限。
     *
     * @param scopes   列权限范围
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param page     页面资源
     */
    private void collectPageColumnPermissionScopes(Map<String, Set<String>> scopes, Long systemId,
                                                   Long menuId, PermissionResource.PageResource page) {
        if (page == null) {
            return;
        }
        String key = systemId + ":" + menuId + ":" + page.getPageId();
        Set<String> columnCodes = scopes.computeIfAbsent(key, ignored -> new HashSet<>());
        if (page.getColumns() != null) {
            page.getColumns().forEach(column -> {
                if (column != null && column.getCode() != null) {
                    columnCodes.add(column.getCode());
                }
            });
        }
        if (page.getChildren() != null) {
            for (PermissionResource.PageResource child : page.getChildren()) {
                collectPageColumnPermissionScopes(scopes, systemId, menuId, child);
            }
        }
    }

    @Override
    public DataScopePermission getDataScope(Long userId) {
        return dataScopeService.getDataScope(userId);
    }

}
