package com.hk.system.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.datascope.annotation.DataScope;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysRole;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.domain.SysBtn;
import com.hk.system.domain.SysMenu;
import com.hk.system.domain.SysPage;
import com.hk.system.domain.SysRoleBtn;
import com.hk.system.domain.SysRoleDept;
import com.hk.system.domain.SysRoleMenu;
import com.hk.system.domain.SysRolePage;
import com.hk.system.domain.SysRoleSystem;
import com.hk.system.domain.SysSystemMenu;
import com.hk.system.domain.SysUserRole;
import com.hk.system.domain.vo.SysRoleResourceTree;
import com.hk.system.domain.vo.SysSystemResourceTreeNode;
import com.hk.system.mapper.SysBtnMapper;
import com.hk.system.mapper.SysMenuMapper;
import com.hk.system.mapper.SysPageMapper;
import com.hk.system.mapper.SysRoleBtnMapper;
import com.hk.system.mapper.SysRoleDeptMapper;
import com.hk.system.mapper.SysRoleMapper;
import com.hk.system.mapper.SysRoleMenuMapper;
import com.hk.system.mapper.SysRolePageMapper;
import com.hk.system.mapper.SysRoleSystemMapper;
import com.hk.system.mapper.SysSystemMapper;
import com.hk.system.mapper.SysSystemMenuMapper;
import com.hk.system.mapper.SysUserRoleMapper;
import com.hk.system.service.ISysRoleService;

/**
 * 角色业务层处理
 *
 * @author hk
 */
@Service
public class SysRoleServiceImpl implements ISysRoleService {
    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysRoleMenuMapper roleMenuMapper;

    @Resource
    private SysUserRoleMapper userRoleMapper;

    @Resource
    private SysRoleDeptMapper roleDeptMapper;

    @Resource
    private SysRoleSystemMapper roleSystemMapper;

    @Resource
    private SysRolePageMapper rolePageMapper;

    @Resource
    private SysRoleBtnMapper roleBtnMapper;

    @Resource
    private SysSystemMapper systemMapper;

    @Resource
    private SysSystemMenuMapper systemMenuMapper;

    @Resource
    private SysMenuMapper menuMapper;

    @Resource
    private SysPageMapper pageMapper;

    @Resource
    private SysBtnMapper btnMapper;

    @Override
    @DataScope(deptAlias = "d")
    public List<SysRole> selectRoleList(SysRole role) {
        return roleMapper.selectRoleList(role);
    }

    @Override
    public List<SysRole> selectRolesByUserId(Long userId) {
        List<SysRole> userRoles = roleMapper.selectRolePermissionByUserId(userId);
        List<SysRole> roles = selectRoleAll();
        for (SysRole role : roles) {
            for (SysRole userRole : userRoles) {
                if (role.getRoleId().longValue() == userRole.getRoleId().longValue()) {
                    role.setFlag(true);
                    break;
                }
            }
        }
        return roles;
    }

    @Override
    public Set<String> selectRolePermissionByUserId(Long userId) {
        List<SysRole> perms = roleMapper.selectRolePermissionByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (SysRole perm : perms) {
            if (StringUtils.isNotNull(perm)) {
                permsSet.addAll(Arrays.asList(perm.getRoleKey().trim().split(",")));
            }
        }
        return permsSet;
    }

    @Override
    public List<SysRole> selectRoleAll() {
        return SpringUtils.getAopProxy(this).selectRoleList(new SysRole());
    }

    @Override
    public List<Long> selectRoleListByUserId(Long userId) {
        return roleMapper.selectRoleListByUserId(userId);
    }

    @Override
    public SysRole selectRoleById(Long roleId) {
        SysRole role = roleMapper.selectRoleById(roleId);
        if (StringUtils.isNotNull(role)) {
            List<Long> systemIds = systemMapper.selectSystemListByRoleId(roleId);
            role.setSystemIds(systemIds.toArray(new Long[0]));
            role.setMenuIds(roleMenuMapper.selectMenuIdsByRoleId(roleId).toArray(new Long[0]));
            role.setPageIds(rolePageMapper.selectPageIdsByRoleId(roleId).toArray(new Long[0]));
            role.setBtnIds(roleBtnMapper.selectBtnIdsByRoleId(roleId).toArray(new Long[0]));
        }
        return role;
    }

    @Override
    public SysRoleResourceTree selectRoleResourceTree(Long roleId) {
        List<SysSystem> systems = systemMapper.selectSystemAll();
        List<SysMenu> menus = menuMapper.selectMenuList(new SysMenu());
        List<SysPage> pages = pageMapper.selectPageAll();
        List<SysBtn> buttons = btnMapper.selectBtnAll();
        List<SysSystemMenu> systemMenus = systemMenuMapper.selectSystemMenuAll();

        Map<Long, SysMenu> menuById = menus.stream()
                .collect(Collectors.toMap(SysMenu::getMenuId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Map<Long, List<Long>> menuIdsBySystem = systemMenus.stream().collect(Collectors.groupingBy(
                SysSystemMenu::getSystemId, LinkedHashMap::new,
                Collectors.mapping(SysSystemMenu::getMenuId, Collectors.toList())));
        Map<Long, List<SysPage>> pagesByMenu = pages.stream().filter(page -> page.getMenuId() != null)
                .collect(Collectors.groupingBy(SysPage::getMenuId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<SysBtn>> buttonsByPage = buttons.stream().filter(button -> button.getPageId() != null)
                .collect(Collectors.groupingBy(SysBtn::getPageId, LinkedHashMap::new, Collectors.toList()));

        List<SysSystemResourceTreeNode> roots = new ArrayList<>();
        for (SysSystem system : systems) {
            SysSystemResourceTreeNode systemNode = resourceNode("system", system.getSystemId(),
                    system.getSystemName(), "SYSTEM");
            Map<Long, SysSystemResourceTreeNode> menuNodes = new LinkedHashMap<>();
            for (Long menuId : menuIdsBySystem.getOrDefault(system.getSystemId(), List.of())) {
                SysMenu menu = menuById.get(menuId);
                if (menu != null) {
                    menuNodes.put(menuId, resourceNode("menu", menuId, menu.getMenuName(), "MENU"));
                }
            }
            for (Long menuId : menuIdsBySystem.getOrDefault(system.getSystemId(), List.of())) {
                SysMenu menu = menuById.get(menuId);
                SysSystemResourceTreeNode menuNode = menuNodes.get(menuId);
                if (menu == null || menuNode == null) {
                    continue;
                }
                attachPages(menuNode, pagesByMenu.getOrDefault(menuId, List.of()), buttonsByPage);
                SysSystemResourceTreeNode parent = menuNodes.get(menu.getParentId());
                if (parent == null) {
                    systemNode.getChildren().add(menuNode);
                } else {
                    parent.getChildren().add(menuNode);
                }
            }
            roots.add(systemNode);
        }

        List<String> checkedKeys = new ArrayList<>();
        if (roleId != null) {
            systemMapper.selectSystemListByRoleId(roleId).forEach(id -> checkedKeys.add("system:" + id));
            roleMenuMapper.selectMenuIdsByRoleId(roleId).forEach(id -> checkedKeys.add("menu:" + id));
            rolePageMapper.selectPageIdsByRoleId(roleId).forEach(id -> checkedKeys.add("page:" + id));
            roleBtnMapper.selectBtnIdsByRoleId(roleId).forEach(id -> checkedKeys.add("btn:" + id));
        }
        return new SysRoleResourceTree(roots, checkedKeys);
    }

    @Override
    public boolean checkRoleNameUnique(SysRole role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRole info = roleMapper.checkRoleNameUnique(role.getRoleName());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public boolean checkRoleKeyUnique(SysRole role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRole info = roleMapper.checkRoleKeyUnique(role.getRoleKey());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public void checkRoleAllowed(SysRole role) {
        if (StringUtils.isNotNull(role.getRoleId()) && role.isAdmin()) {
            throw new ServiceException("不允许操作超级管理员角色");
        }
    }

    @Override
    public void checkRoleDataScope(Long... roleIds) {
        if (!SecurityUtils.isAdmin()) {
            List<Long> ids = Arrays.stream(roleIds).filter(StringUtils::isNotNull).distinct().toList();
            if (ids.isEmpty()) {
                throw new ServiceException("没有权限访问角色数据");
            }
            List<SysRole> roles = roleMapper.selectRoleListByIds(ids);
            Set<Long> accessibleIds = roles.stream().map(SysRole::getRoleId).collect(Collectors.toSet());
            if (accessibleIds.size() != ids.size()) {
                throw new ServiceException("没有权限访问角色数据");
            }
        }
    }

    @Override
    public int countUserRoleByRoleId(Long roleId) {
        return userRoleMapper.countUserRoleByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertRole(SysRole role) {
        int rows = roleMapper.insertRole(role);
        replaceRoleResources(role);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateRole(SysRole role) {
        int rows = roleMapper.updateRole(role);
        replaceRoleResources(role);
        return rows;
    }

    @Override
    public int updateRoleStatus(SysRole role) {
        return roleMapper.updateRole(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int authDataScope(SysRole role) {
        roleMapper.updateRole(role);
        roleDeptMapper.deleteRoleDeptByRoleId(role.getRoleId());
        return insertRoleDept(role);
    }

    public int insertRoleMenu(SysRole role) {
        int rows = 1;
        if (role.getMenuIds() == null || role.getMenuIds().length == 0) {
            return rows;
        }
        List<SysRoleMenu> list = new ArrayList<>();
        for (Long menuId : distinctIds(role.getMenuIds())) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(role.getRoleId());
            rm.setMenuId(menuId);
            list.add(rm);
        }
        if (!list.isEmpty()) {
            rows = roleMenuMapper.batchRoleMenu(list);
        }
        return rows;
    }

    public int insertRoleDept(SysRole role) {
        int rows = 1;
        if (role.getDeptIds() == null || role.getDeptIds().length == 0) {
            return rows;
        }
        List<SysRoleDept> list = new ArrayList<>();
        for (Long deptId : role.getDeptIds()) {
            SysRoleDept rd = new SysRoleDept();
            rd.setRoleId(role.getRoleId());
            rd.setDeptId(deptId);
            list.add(rd);
        }
        if (!list.isEmpty()) {
            rows = roleDeptMapper.batchRoleDept(list);
        }
        return rows;
    }

    public int insertRoleSystem(SysRole role) {
        int rows = 1;
        if (role.getSystemIds() == null || role.getSystemIds().length == 0) {
            return rows;
        }
        List<SysRoleSystem> list = new ArrayList<>();
        for (Long systemId : distinctIds(role.getSystemIds())) {
            SysRoleSystem rs = new SysRoleSystem();
            rs.setRoleId(role.getRoleId());
            rs.setSystemId(systemId);
            list.add(rs);
        }
        if (!list.isEmpty()) {
            rows = roleSystemMapper.batchRoleSystem(list);
        }
        return rows;
    }

    private int insertRolePage(SysRole role) {
        List<SysRolePage> list = distinctIds(role.getPageIds()).stream().map(pageId -> {
            SysRolePage relation = new SysRolePage();
            relation.setRoleId(role.getRoleId());
            relation.setPageId(pageId);
            return relation;
        }).toList();
        return list.isEmpty() ? 1 : rolePageMapper.batchRolePage(list);
    }

    private int insertRoleBtn(SysRole role) {
        List<SysRoleBtn> list = distinctIds(role.getBtnIds()).stream().map(btnId -> {
            SysRoleBtn relation = new SysRoleBtn();
            relation.setRoleId(role.getRoleId());
            relation.setBtnId(btnId);
            return relation;
        }).toList();
        return list.isEmpty() ? 1 : roleBtnMapper.batchRoleBtn(list);
    }

    private void replaceRoleResources(SysRole role) {
        Long roleId = role.getRoleId();
        roleSystemMapper.deleteRoleSystemByRoleId(roleId);
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        rolePageMapper.deleteRolePageByRoleId(roleId);
        roleBtnMapper.deleteRoleBtnByRoleId(roleId);
        insertRoleSystem(role);
        insertRoleMenu(role);
        insertRolePage(role);
        insertRoleBtn(role);
    }

    private List<Long> distinctIds(Long[] ids) {
        if (ids == null) {
            return List.of();
        }
        return Arrays.stream(ids).filter(StringUtils::isNotNull).distinct().toList();
    }

    private SysSystemResourceTreeNode resourceNode(String prefix, Long id, String label, String type) {
        return new SysSystemResourceTreeNode(prefix + ":" + id, label, type, false);
    }

    private void attachPages(SysSystemResourceTreeNode menuNode, List<SysPage> pages,
            Map<Long, List<SysBtn>> buttonsByPage) {
        Map<Long, SysSystemResourceTreeNode> pageNodes = new LinkedHashMap<>();
        for (SysPage page : pages) {
            SysSystemResourceTreeNode pageNode = resourceNode("page", page.getPageId(), page.getPageName(), "PAGE");
            for (SysBtn button : buttonsByPage.getOrDefault(page.getPageId(), List.of())) {
                pageNode.getChildren().add(resourceNode("btn", button.getBtnId(), button.getBtnName(), "BTN"));
            }
            pageNodes.put(page.getPageId(), pageNode);
        }
        for (SysPage page : pages) {
            SysSystemResourceTreeNode pageNode = pageNodes.get(page.getPageId());
            SysSystemResourceTreeNode parent = pageNodes.get(page.getParentId());
            if (parent == null) {
                menuNode.getChildren().add(pageNode);
            } else {
                parent.getChildren().add(pageNode);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleById(Long roleId) {
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        roleDeptMapper.deleteRoleDeptByRoleId(roleId);
        roleSystemMapper.deleteRoleSystemByRoleId(roleId);
        rolePageMapper.deleteRolePageByRoleId(roleId);
        roleBtnMapper.deleteRoleBtnByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleByIds(Long[] roleIds) {
        for (Long roleId : roleIds) {
            checkRoleAllowed(new SysRole(roleId));
            checkRoleDataScope(roleId);
            SysRole role = selectRoleById(roleId);
            if (countUserRoleByRoleId(roleId) > 0) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        roleMenuMapper.deleteRoleMenu(roleIds);
        roleDeptMapper.deleteRoleDept(roleIds);
        roleSystemMapper.deleteRoleSystem(roleIds);
        rolePageMapper.deleteRolePage(roleIds);
        roleBtnMapper.deleteRoleBtn(roleIds);
        return roleMapper.deleteRoleByIds(roleIds);
    }

    @Override
    public int deleteAuthUser(SysUserRole userRole) {
        return userRoleMapper.deleteUserRoleInfo(userRole);
    }

    @Override
    public int deleteAuthUsers(Long roleId, Long[] userIds) {
        return userRoleMapper.deleteUserRoleInfos(roleId, userIds);
    }

    @Override
    public int insertAuthUsers(Long roleId, Long[] userIds) {
        List<SysUserRole> list = new ArrayList<>();
        for (Long userId : userIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        return userRoleMapper.batchUserRole(list);
    }
}
