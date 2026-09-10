package com.hk.system.service.impl;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataScopeSnapshot;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.domain.Dept;
import com.hk.system.domain.Role;
import com.hk.system.domain.User;
import com.hk.system.mapper.DeptMapper;
import com.hk.system.mapper.RoleDeptMapper;
import com.hk.system.mapper.RoleMapper;
import com.hk.system.mapper.UserMapper;
import com.hk.system.service.IPermissionService;
import com.hk.system.service.IRoleService;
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
     * 用户数据访问层。
     */
    @Resource
    private UserMapper userMapper;

    /**
     * 角色数据访问层。
     */
    @Resource
    private RoleMapper roleMapper;

    /**
     * 角色部门数据访问层。
     */
    @Resource
    private RoleDeptMapper roleDeptMapper;

    /**
     * 部门数据访问层。
     */
    @Resource
    private DeptMapper deptMapper;

    /**
     * 角色服务。
     */
    @Resource
    private IRoleService roleService;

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
    public DataScopeSnapshot resolveDataScopeSnapshot(Long userId) {
        User user = userMapper.selectUserById(userId);
        if (user == null) {
            throw new ServiceException("当前用户不存在");
        }
        return resolveDataScopeSnapshot(user);
    }

    /**
     * 按当前用户角色计算结构化数据权限快照。
     *
     * @param user 当前用户
     * @return 数据权限快照
     */
    private DataScopeSnapshot resolveDataScopeSnapshot(User user) {
        DataScopeSnapshot snapshot = new DataScopeSnapshot();
        snapshot.setUserId(user.getUserId());
        if (user.isAdmin()) {
            snapshot.setAllData(true);
            return snapshot;
        }
        List<Role> roles = roleMapper.selectRolePermissionByUserId(user.getUserId());
        Set<Long> deptIds = new LinkedHashSet<>();
        List<Long> customRoleIds = new ArrayList<>();
        for (Role role : roles) {
            if (!UserConstants.ROLE_NORMAL.equals(role.getStatus())) {
                continue;
            }
            String scope = role.getDataScope();
            if (Constants.Dept.DATA_SCOPE_ALL.equals(scope)) {
                snapshot.setAllData(true);
                return snapshot;
            }
            if (Constants.Dept.DATA_SCOPE_CUSTOM.equals(scope)) {
                customRoleIds.add(role.getRoleId());
            } else if (Constants.Dept.DATA_SCOPE_DEPT.equals(scope)) {
                addDept(deptIds, user.getDeptId());
            } else if (Constants.Dept.DATA_SCOPE_DEPT_AND_CHILD.equals(scope)) {
                addDept(deptIds, user.getDeptId());
                if (user.getDeptId() != null) {
                    for (Dept dept : deptMapper.selectChildrenDeptById(user.getDeptId())) {
                        addDept(deptIds, dept.getDeptId());
                    }
                }
            } else if (Constants.Dept.DATA_SCOPE_SELF.equals(scope)) {
                snapshot.setSelfData(true);
            }
        }
        if (!customRoleIds.isEmpty()) {
            deptIds.addAll(roleDeptMapper.selectDeptIdsByRoleIds(customRoleIds));
        }
        snapshot.setDeptIds(deptIds);
        return snapshot;
    }

    /**
     * 将有效部门标识加入权限集合。
     *
     * @param deptIds 部门标识集合
     * @param deptId  待加入部门标识
     */
    private void addDept(Set<Long> deptIds, Long deptId) {
        if (deptId != null) {
            deptIds.add(deptId);
        }
    }
}
