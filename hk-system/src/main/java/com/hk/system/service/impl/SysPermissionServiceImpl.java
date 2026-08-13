package com.hk.system.service.impl;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataScopeSnapshot;
import com.hk.system.api.domain.SysDept;
import com.hk.system.api.domain.SysRole;
import com.hk.system.api.domain.SysUser;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.mapper.SysDeptMapper;
import com.hk.system.mapper.SysRoleDeptMapper;
import com.hk.system.mapper.SysRoleMapper;
import com.hk.system.mapper.SysUserMapper;
import com.hk.system.service.ISysPermissionService;
import com.hk.system.service.ISysRoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 系统权限计算服务实现。
 *
 * @author hk
 * @date 2026-08-13 10:10:00
 */
@Service
public class SysPermissionServiceImpl implements ISysPermissionService {

    /**
     * 用户数据访问层。
     */
    @Resource
    private SysUserMapper userMapper;

    /**
     * 角色数据访问层。
     */
    @Resource
    private SysRoleMapper roleMapper;

    /**
     * 角色部门数据访问层。
     */
    @Resource
    private SysRoleDeptMapper roleDeptMapper;

    /**
     * 部门数据访问层。
     */
    @Resource
    private SysDeptMapper deptMapper;

    /**
     * 角色服务。
     */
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

    @Override
    public DataScopeSnapshot resolveDataScopeSnapshot(Long userId) {
        SysUser user = userMapper.selectUserById(userId);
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
    private DataScopeSnapshot resolveDataScopeSnapshot(SysUser user) {
        DataScopeSnapshot snapshot = new DataScopeSnapshot();
        snapshot.setUserId(user.getUserId());
        if (user.isAdmin()) {
            snapshot.setAllData(true);
            return snapshot;
        }
        List<SysRole> roles = roleMapper.selectRolePermissionByUserId(user.getUserId());
        Set<Long> deptIds = new LinkedHashSet<>();
        List<Long> customRoleIds = new ArrayList<>();
        for (SysRole role : roles) {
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
                    for (SysDept dept : deptMapper.selectChildrenDeptById(user.getDeptId())) {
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
     * @param deptId 待加入部门标识
     */
    private void addDept(Set<Long> deptIds, Long deptId) {
        if (deptId != null) {
            deptIds.add(deptId);
        }
    }
}
