package com.hk.system.service.impl;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.api.domain.SysRole;
import com.hk.system.api.domain.SysUser;
import com.hk.system.service.ISysMenuService;
import com.hk.system.service.ISysPermissionService;
import com.hk.system.service.ISysRoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户权限处理
 *
 * @author hk
 */
@Service
public class SysPermissionServiceImpl implements ISysPermissionService {
    @Resource
    private ISysRoleService roleService;

    @Resource
    private ISysMenuService menuService;

    /**
     * 获取角色数据权限
     *
     * @param user 用户信息
     * @return 角色权限信息
     */
    @Override
    public Set<String> getRolePermission(SysUser user) {
        Set<String> roles = new HashSet<String>();
        // 管理员拥有所有权限
        if (user.isAdmin()) {
            roles.add(Constants.SUPER_ADMIN);
        } else {
            roles.addAll(roleService.selectRolePermissionByUserId(user.getUserId()));
        }
        return roles;
    }

    /**
     * 获取菜单数据权限
     *
     * @param user 用户信息
     * @return 菜单权限信息
     */
    @Override
    public Set<String> getMenuPermission(SysUser user) {
        Set<String> perms = new HashSet<String>();
        // 管理员拥有所有权限
        if (user.isAdmin()) {
            perms.add(Constants.ALL_PERMISSION);
        } else {
            List<SysRole> roles = user.getRoles();
            if (!CollectionUtils.isEmpty(roles)) {
                // 多角色设置permissions属性，以便数据权限匹配权限
                List<SysRole> normalRoles = roles.stream()
                        .filter(role -> StringUtils.equals(role.getStatus(), UserConstants.ROLE_NORMAL))
                        .filter(role -> !role.isAdmin())
                        .toList();
                List<Long> roleIds = normalRoles.stream().map(SysRole::getRoleId).toList();
                Map<Long, Set<String>> rolePermsMap = menuService.selectMenuPermsByRoleIds(roleIds);
                perms.addAll(normalRoles.stream()
                        .flatMap(role -> {
                            Set<String> rolePerms = rolePermsMap.getOrDefault(role.getRoleId(), Set.of());
                            role.setPermissions(rolePerms);
                            return rolePerms.stream();
                        })
                        .collect(Collectors.toSet()));
            } else {
                perms.addAll(menuService.selectMenuPermsByUserId(user.getUserId()));
            }
        }
        return perms;
    }
}

