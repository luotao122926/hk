package com.hk.system.service.impl;

import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.convert.RoleConvert;
import com.hk.system.api.domain.Role;
import com.hk.system.api.domain.System;
import com.hk.system.api.domain.dto.RoleDTO;
import com.hk.system.domain.*;
import com.hk.system.domain.vo.RoleResourceTree;
import com.hk.system.domain.vo.SystemResourceTreeNode;
import com.hk.system.mapper.*;
import com.hk.system.service.IRoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色业务层处理
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
@Service
public class RoleServiceImpl extends BatchServiceImpl<RoleMapper, Role> implements IRoleService {
    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private RoleDeptMapper roleDeptMapper;

    @Resource
    private RoleSystemMapper roleSystemMapper;

    @Resource
    private RolePageMapper rolePageMapper;

    @Resource
    private RoleBtnMapper roleBtnMapper;

    @Resource
    private RoleColumnMapper roleColumnMapper;

    /**
     * 角色租户关系数据访问层。
     */
    @Resource
    private RoleTenantMapper roleTenantMapper;

    /**
     * 租户数据访问层。
     */
    @Resource
    private TenantMapper tenantMapper;

    @Resource
    private SystemMapper systemMapper;

    @Resource
    private SystemMenuMapper systemMenuMapper;

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private PageMapper pageMapper;

    @Resource
    private BtnMapper btnMapper;

    @Resource
    private ColumnMapper columnMapper;

    @Resource
    private MenuPageMapper menuPageMapper;

    @Resource
    private RoleConvert roleConvert;

    @Override
    public List<Role> selectRoleList(Role role) {
        return roleMapper.selectRoleList(role);
    }

    @Override
    public List<RoleDTO> selectRolesByUserId(Long userId) {
        List<Role> userRoles = roleMapper.selectRolePermissionByUserId(userId);
        List<RoleDTO> roles = roleConvert.toDtoList(selectRoleAll());
        for (RoleDTO role : roles) {
            for (Role userRole : userRoles) {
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
        List<Role> roles = roleMapper.selectRolePermissionByUserId(userId);
        Set<String> roleKeys = new HashSet<>();
        for (Role role : roles) {
            if (StringUtils.isNotNull(role)) {
                roleKeys.addAll(Arrays.asList(role.getRoleKey().trim().split(",")));
            }
        }
        return roleKeys;
    }

    @Override
    public List<Role> selectRoleAll() {
        return SpringUtils.getAopProxy(this).selectRoleList(new Role());
    }

    @Override
    public List<Long> selectRoleListByUserId(Long userId) {
        return roleMapper.selectRoleListByUserId(userId);
    }

    @Override
    public Role selectRoleById(Long roleId) {
        return roleMapper.selectRoleById(roleId);
    }

    @Override
    public RoleDTO selectRoleDetailById(Long roleId) {
        RoleDTO role = roleConvert.toDto(roleMapper.selectRoleById(roleId));
        if (StringUtils.isNotNull(role)) {
            List<Long> systemIds = systemMapper.selectSystemListByRoleId(roleId);
            role.setSystemIds(systemIds.toArray(new Long[0]));
            role.setMenuIds(roleMenuMapper.selectMenuIdsByRoleId(roleId).toArray(new Long[0]));
            role.setPageIds(rolePageMapper.selectPageIdsByRoleId(roleId).toArray(new Long[0]));
            role.setBtnIds(roleBtnMapper.selectBtnIdsByRoleId(roleId).toArray(new Long[0]));
            role.setColumnIds(roleColumnMapper.selectColumnIdsByRoleId(roleId).toArray(new Long[0]));
            role.setTenantIds(roleTenantMapper.selectTenantIdsByRoleId(roleId).toArray(new Long[0]));
        }
        return role;
    }

    @Override
    public RoleResourceTree selectRoleResourceTree(Long roleId) {
        List<System> systems = systemMapper.selectSystemAll();
        List<Menu> menus = menuMapper.selectMenuList(new com.hk.system.domain.dto.MenuDTO());
        List<Page> pages = pageMapper.selectPageAll();
        List<Btn> buttons = btnMapper.selectBtnAll();
        List<Column> columns = columnMapper.selectColumnAll();
        List<SystemMenu> systemMenus = systemMenuMapper.selectSystemMenuAll();
        List<MenuPage> menuPages = menuPageMapper.selectMenuPageList(new MenuPage());

        Map<Long, Menu> menuById = menus.stream()
                .collect(Collectors.toMap(Menu::getMenuId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Map<Long, Page> pageById = pages.stream()
                .collect(Collectors.toMap(Page::getPageId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Map<Long, List<MenuPage>> menuPagesByMenu = menuPages.stream()
                .filter(item -> item.getMenuId() != null && item.getPageId() != null)
                .collect(Collectors.groupingBy(MenuPage::getMenuId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<Long>> menuIdsBySystem = systemMenus.stream().collect(Collectors.groupingBy(
                SystemMenu::getSystemId, LinkedHashMap::new,
                Collectors.mapping(SystemMenu::getMenuId, Collectors.toList())));
        Map<Long, List<Btn>> buttonsByPage = buttons.stream()
                .filter(item -> item.getPageId() != null && UserConstants.NORMAL.equals(item.getStatus()))
                .collect(Collectors.groupingBy(Btn::getPageId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<Column>> columnsByPage = columns.stream()
                .filter(item -> item.getPageId() != null)
                .collect(Collectors.groupingBy(Column::getPageId, LinkedHashMap::new, Collectors.toList()));

        List<SystemResourceTreeNode> roots = new ArrayList<>();
        for (System system : systems) {
            SystemResourceTreeNode systemNode = resourceNode("system", system.getSystemId(),
                    system.getSystemName(), "SYSTEM");
            Map<Long, SystemResourceTreeNode> menuNodes = new LinkedHashMap<>();
            for (Long menuId : menuIdsBySystem.getOrDefault(system.getSystemId(), List.of())) {
                Menu menu = menuById.get(menuId);
                if (menu != null) {
                    menuNodes.put(menuId, new SystemResourceTreeNode(
                            scopeKey(system.getSystemId(), menuId), menu.getMenuName(), "MENU", false));
                }
            }
            for (Long menuId : menuIdsBySystem.getOrDefault(system.getSystemId(), List.of())) {
                Menu menu = menuById.get(menuId);
                SystemResourceTreeNode menuNode = menuNodes.get(menuId);
                if (menu == null || menuNode == null) {
                    continue;
                }
                List<Page> scopedPages = menuPagesByMenu.getOrDefault(menuId, List.of()).stream()
                        .map(item -> pageById.get(item.getPageId()))
                        .filter(Objects::nonNull).toList();
                attachPages(menuNode, system.getSystemId(), menuId, scopedPages, buttonsByPage, columnsByPage);
                SystemResourceTreeNode parent = menuNodes.get(menu.getParentId());
                Objects.requireNonNullElse(parent, systemNode).getChildren().add(menuNode);
            }
            roots.add(systemNode);
        }

        Set<String> validMenuKeys = systemMenus.stream()
                .map(item -> scopeKey(item.getSystemId(), item.getMenuId()))
                .collect(Collectors.toSet());
        Set<String> validPageKeys = systemMenus.stream()
                .flatMap(systemMenu -> menuPagesByMenu.getOrDefault(systemMenu.getMenuId(), List.of()).stream()
                        .map(item -> scopeKey(systemMenu.getSystemId(), systemMenu.getMenuId(), item.getPageId())))
                .collect(Collectors.toSet());
        Set<String> validButtonKeys = systemMenus.stream()
                .flatMap(systemMenu -> menuPagesByMenu.getOrDefault(systemMenu.getMenuId(), List.of()).stream()
                        .flatMap(item -> buttonsByPage.getOrDefault(item.getPageId(), List.of()).stream()
                                .map(button -> scopeKey(systemMenu.getSystemId(), systemMenu.getMenuId(), item.getPageId(),
                                        "btn", button.getBtnId()))))
                .collect(Collectors.toSet());
        Set<String> validColumnKeys = systemMenus.stream()
                .flatMap(systemMenu -> menuPagesByMenu.getOrDefault(systemMenu.getMenuId(), List.of()).stream()
                        .flatMap(item -> columnsByPage.getOrDefault(item.getPageId(), List.of()).stream()
                                .map(column -> scopeKey(systemMenu.getSystemId(), systemMenu.getMenuId(), item.getPageId(),
                                        "column", column.getColumnId()))))
                .collect(Collectors.toSet());
        Set<Long> validSystemIds = systems.stream().map(System::getSystemId).collect(Collectors.toSet());

        List<String> checkedKeys = new ArrayList<>();
        if (roleId != null) {
            systemMapper.selectSystemListByRoleId(roleId).stream()
                    .filter(validSystemIds::contains)
                    .map(systemId -> "system:" + systemId)
                    .forEach(checkedKeys::add);
            roleMenuMapper.selectByRoleId(roleId).forEach(item -> {
                String key = scopeKey(item.getSystemId(), item.getMenuId());
                if (validMenuKeys.contains(key)) {
                    checkedKeys.add(key);
                }
            });
            rolePageMapper.selectByRoleId(roleId).stream()
                    .map(item -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId()))
                    .filter(validPageKeys::contains)
                    .forEach(checkedKeys::add);
            roleBtnMapper.selectByRoleId(roleId).stream()
                    .map(item -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId(), "btn", item.getBtnId()))
                    .filter(validButtonKeys::contains)
                    .forEach(checkedKeys::add);
            roleColumnMapper.selectByRoleId(roleId).stream()
                    .map(item -> scopeKey(item.getSystemId(), item.getMenuId(), item.getPageId(), "column", item.getColumnId()))
                    .filter(validColumnKeys::contains)
                    .forEach(checkedKeys::add);
        }
        return new RoleResourceTree(roots, checkedKeys.stream().distinct().toList());
    }

    @Override
    public boolean checkRoleNameUnique(Role role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        Role info = roleMapper.checkRoleNameUnique(role.getRoleName());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public boolean checkRoleKeyUnique(Role role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        Role info = roleMapper.checkRoleKeyUnique(role.getRoleKey());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    @Override
    public void checkRoleAllowed(Role role) {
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
            List<Role> roles = roleMapper.selectRoleListByIds(ids);
            Set<Long> accessibleIds = roles.stream().map(Role::getRoleId).collect(Collectors.toSet());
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
    public int insertRole(RoleDTO role) {
        Role entity = roleConvert.toEntity(role);
        int rows = roleMapper.insert(entity);
        role.setRoleId(entity.getRoleId());
        replaceRoleResources(role);
        replaceRoleTenants(role);
        return rows;
    }

    @Override
    public int batchInsert(List<Role> list) {
        return list == null || list.isEmpty() ? 0 : roleMapper.batchInsert(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateRole(RoleDTO role) {
        int rows = roleMapper.updateById(roleConvert.toEntity(role));
        replaceRoleResources(role);
        if (role.getTenantIds() != null) {
            replaceRoleTenants(role);
        }
        return rows;
    }

    @Override
    public int updateRoleStatus(Role role) {
        return roleMapper.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int authDataScope(RoleDTO role) {
        roleMapper.updateById(roleConvert.toEntity(role));
        roleDeptMapper.deleteRoleDeptByRoleId(role.getRoleId());
        return insertRoleDept(role);
    }

    /**
     * 修改角色可访问的租户范围。
     *
     * @param role 角色及租户授权信息
     * @return 处理结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int authTenantScope(RoleDTO role) {
        if (role.getRoleId() == null) {
            throw new ServiceException("角色标识不能为空");
        }
        if (role.getTenantIds() == null) {
            role.setTenantIds(new Long[0]);
        }
        replaceRoleTenants(role);
        return 1;
    }

    public int insertRoleMenu(RoleDTO role) {
        int rows = 1;
        if (role.getMenuIds() == null || role.getMenuIds().length == 0) {
            return rows;
        }
        List<RoleMenu> list = new ArrayList<>();
        for (Long menuId : distinctIds(role.getMenuIds())) {
            RoleMenu rm = new RoleMenu();
            rm.setRoleId(role.getRoleId());
            rm.setMenuId(menuId);
            list.add(rm);
        }
        if (!list.isEmpty()) {
            rows = roleMenuMapper.batchRoleMenu(list);
        }
        return rows;
    }

    public int insertRoleDept(RoleDTO role) {
        int rows = 1;
        if (role.getDeptIds() == null || role.getDeptIds().length == 0) {
            return rows;
        }
        List<RoleDept> list = new ArrayList<>();
        for (Long deptId : role.getDeptIds()) {
            RoleDept rd = new RoleDept();
            rd.setRoleId(role.getRoleId());
            rd.setDeptId(deptId);
            list.add(rd);
        }
        if (!list.isEmpty()) {
            rows = roleDeptMapper.batchRoleDept(list);
        }
        return rows;
    }

    public int insertRoleSystem(RoleDTO role) {
        int rows = 1;
        if (role.getSystemIds() == null || role.getSystemIds().length == 0) {
            return rows;
        }
        List<RoleSystem> list = new ArrayList<>();
        for (Long systemId : distinctIds(role.getSystemIds())) {
            RoleSystem rs = new RoleSystem();
            rs.setRoleId(role.getRoleId());
            rs.setSystemId(systemId);
            list.add(rs);
        }
        if (!list.isEmpty()) {
            rows = roleSystemMapper.batchRoleSystem(list);
        }
        return rows;
    }

    private int insertRolePage(RoleDTO role) {
        List<RolePage> list = distinctIds(role.getPageIds()).stream().map(pageId -> {
            RolePage relation = new RolePage();
            relation.setRoleId(role.getRoleId());
            relation.setPageId(pageId);
            return relation;
        }).toList();
        return list.isEmpty() ? 1 : rolePageMapper.batchRolePage(list);
    }

    private int insertRoleBtn(RoleDTO role) {
        List<RoleBtn> list = distinctIds(role.getBtnIds()).stream().map(btnId -> {
            RoleBtn relation = new RoleBtn();
            relation.setRoleId(role.getRoleId());
            relation.setBtnId(btnId);
            return relation;
        }).toList();
        return list.isEmpty() ? 1 : roleBtnMapper.batchRoleBtn(list);
    }

    /**
     * 全量替换角色的系统及上下文资源权限。
     *
     * @param role 角色授权信息
     */
    private void replaceRoleResources(RoleDTO role) {
        Long roleId = role.getRoleId();
        boolean contextualResources = role.getResourceGrants() != null && !role.getResourceGrants().isEmpty();
        if (contextualResources) {
            validateContextualResources(role);
        }
        roleSystemMapper.deleteRoleSystemByRoleId(roleId);
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        rolePageMapper.deleteRolePageByRoleId(roleId);
        roleBtnMapper.deleteRoleBtnByRoleId(roleId);
        roleColumnMapper.deleteRoleColumnByRoleId(roleId);
        if (contextualResources) {
            insertContextualResources(role);
            return;
        }
        insertRoleSystem(role);
        List<Long> selectedSystems = distinctIds(role.getSystemIds());
        Set<Long> selectedMenus = new HashSet<>(distinctIds(role.getMenuIds()));
        if (!selectedSystems.isEmpty() && !selectedMenus.isEmpty()) {
            List<RoleMenu> menus = systemMenuMapper.selectSystemMenuAll().stream()
                    .filter(item -> selectedSystems.contains(item.getSystemId()) && selectedMenus.contains(item.getMenuId()))
                    .map(item -> {
                        RoleMenu relation = new RoleMenu();
                        relation.setRoleId(roleId);
                        relation.setSystemId(item.getSystemId());
                        relation.setMenuId(item.getMenuId());
                        return relation;
                    }).toList();
            if (!menus.isEmpty()) roleMenuMapper.batchRoleMenu(menus);
        }
    }

    /**
     * 原子替换角色允许访问的租户集合。
     *
     * @param role 角色授权信息
     */
    private void replaceRoleTenants(RoleDTO role) {
        roleTenantMapper.deleteByRoleId(role.getRoleId());
        List<Long> tenantIds = distinctIds(role.getTenantIds());
        if (!tenantIds.isEmpty() && tenantMapper.selectByIds(tenantIds).size() != tenantIds.size()) {
            throw new ServiceException("提交的租户权限包含不存在的租户");
        }
        List<RoleTenant> relations = tenantIds.stream().map(tenantId -> {
            RoleTenant relation = new RoleTenant();
            relation.setRoleId(role.getRoleId());
            relation.setTenantId(tenantId);
            return relation;
        }).toList();
        if (!relations.isEmpty()) {
            roleTenantMapper.batchInsert(relations);
        }
    }

    /**
     * 校验角色上下文资源是否属于当前有效资源关系。
     *
     * @param role 角色授权信息
     */
    private void validateContextualResources(RoleDTO role) {
        Set<String> validMenus = systemMenuMapper.selectSystemMenuAll().stream()
                .map(item -> item.getSystemId() + ":" + item.getMenuId()).collect(Collectors.toSet());
        List<MenuPage> menuPages = menuPageMapper.selectMenuPageList(new MenuPage());
        Set<String> validMenuPages = menuPages.stream()
                .map(item -> item.getMenuId() + ":" + item.getPageId()).collect(Collectors.toSet());
        Map<Long, List<Long>> buttonIdsByPage = btnMapper.selectBtnAll().stream()
                .filter(item -> item.getPageId() != null && UserConstants.NORMAL.equals(item.getStatus()))
                .collect(Collectors.groupingBy(Btn::getPageId, LinkedHashMap::new,
                        Collectors.mapping(Btn::getBtnId, Collectors.toList())));
        Set<String> validButtons = menuPages.stream()
                .flatMap(item -> buttonIdsByPage.getOrDefault(item.getPageId(), List.of()).stream()
                        .map(btnId -> item.getMenuId() + ":" + item.getPageId() + ":" + btnId))
                .collect(Collectors.toSet());
        Set<String> validColumns = columnMapper.selectColumnAll().stream()
                .filter(item -> item.getPageId() != null)
                .map(item -> item.getPageId() + ":" + item.getColumnId())
                .collect(Collectors.toSet());

        for (var grant : role.getResourceGrants()) {
            if (grant == null || grant.getSystemId() == null || grant.getMenuId() == null) {
                throw new ServiceException("系统、菜单权限不能为空");
            }
            Long systemId = grant.getSystemId();
            Long menuId = grant.getMenuId();
            Long pageId = grant.getPageId();
            if (!validMenus.contains(systemId + ":" + menuId)) {
                throw new ServiceException("提交的菜单不属于当前系统");
            }
            if (pageId == null) {
                if ((grant.getBtnIds() != null && !grant.getBtnIds().isEmpty())
                        || (grant.getColumnIds() != null && !grant.getColumnIds().isEmpty())) {
                    throw new ServiceException("按钮、列权限必须关联页面");
                }
                continue;
            }
            if (!validMenuPages.contains(menuId + ":" + pageId)) {
                throw new ServiceException("提交的页面不属于当前菜单");
            }
            for (Long btnId : distinctIds(grant.getBtnIds() == null ? null : grant.getBtnIds().toArray(new Long[0]))) {
                if (!validButtons.contains(menuId + ":" + pageId + ":" + btnId)) {
                    throw new ServiceException("按钮不属于当前页面");
                }
            }
            for (Long columnId : distinctIds(grant.getColumnIds() == null ? null : grant.getColumnIds().toArray(new Long[0]))) {
                if (!validColumns.contains(pageId + ":" + columnId)) {
                    throw new ServiceException("列不属于当前页面");
                }
            }
        }
    }

    /**
     * 批量保存已通过校验的角色上下文资源权限。
     *
     * @param role 角色授权信息
     */
    private void insertContextualResources(RoleDTO role) {
        List<RoleSystem> systems = new ArrayList<>();
        List<RoleMenu> menus = new ArrayList<>();
        List<RolePage> pages = new ArrayList<>();
        List<RoleBtn> buttons = new ArrayList<>();
        List<RoleColumn> columns = new ArrayList<>();
        Set<String> systemKeys = new HashSet<>();
        Set<String> menuKeys = new HashSet<>();
        Set<String> pageKeys = new HashSet<>();
        Set<String> buttonKeys = new HashSet<>();
        Set<String> columnKeys = new HashSet<>();
        for (var grant : role.getResourceGrants()) {
            Long systemId = grant.getSystemId();
            Long menuId = grant.getMenuId();
            Long pageId = grant.getPageId();
            if (systemKeys.add(systemId.toString())) {
                RoleSystem item = new RoleSystem();
                item.setRoleId(role.getRoleId());
                item.setSystemId(systemId);
                systems.add(item);
            }
            if (menuKeys.add(systemId + ":" + menuId)) {
                RoleMenu item = new RoleMenu();
                item.setRoleId(role.getRoleId());
                item.setSystemId(systemId);
                item.setMenuId(menuId);
                menus.add(item);
            }
            if (pageId == null) {
                continue;
            }
            if (pageKeys.add(systemId + ":" + menuId + ":" + pageId)) {
                RolePage item = new RolePage();
                item.setRoleId(role.getRoleId());
                item.setSystemId(systemId);
                item.setMenuId(menuId);
                item.setPageId(pageId);
                pages.add(item);
            }
            for (Long btnId : distinctIds(grant.getBtnIds() == null ? null : grant.getBtnIds().toArray(new Long[0]))) {
                String key = systemId + ":" + menuId + ":" + pageId + ":" + btnId;
                if (buttonKeys.add(key)) {
                    RoleBtn item = new RoleBtn();
                    item.setRoleId(role.getRoleId());
                    item.setSystemId(systemId);
                    item.setMenuId(menuId);
                    item.setPageId(pageId);
                    item.setBtnId(btnId);
                    buttons.add(item);
                }
            }
            for (Long columnId : distinctIds(grant.getColumnIds() == null ? null : grant.getColumnIds().toArray(new Long[0]))) {
                String key = systemId + ":" + menuId + ":" + pageId + ":" + columnId;
                if (columnKeys.add(key)) {
                    RoleColumn item = new RoleColumn();
                    item.setRoleId(role.getRoleId());
                    item.setSystemId(systemId);
                    item.setMenuId(menuId);
                    item.setPageId(pageId);
                    item.setColumnId(columnId);
                    columns.add(item);
                }
            }
        }
        if (!systems.isEmpty()) roleSystemMapper.batchRoleSystem(systems);
        if (!menus.isEmpty()) roleMenuMapper.batchRoleMenu(menus);
        if (!pages.isEmpty()) rolePageMapper.batchRolePage(pages);
        if (!buttons.isEmpty()) roleBtnMapper.batchRoleBtn(buttons);
        if (!columns.isEmpty()) roleColumnMapper.batchRoleColumn(columns);
    }

    private List<Long> distinctIds(Long[] ids) {
        if (ids == null) {
            return List.of();
        }
        return Arrays.stream(ids).filter(StringUtils::isNotNull).distinct().toList();
    }

    private SystemResourceTreeNode resourceNode(String prefix, Long id, String label, String type) {
        return new SystemResourceTreeNode(prefix + ":" + id, label, type, false);
    }

    private String scopeKey(Long systemId, Long menuId) {
        return "system:" + systemId + "/menu:" + menuId;
    }

    private String scopeKey(Long systemId, Long menuId, Long pageId, Object... resource) {
        String key = scopeKey(systemId, menuId);
        if (pageId != null) key += "/page:" + pageId;
        if (resource.length > 0) {
            String type = resource[0] instanceof String ? (String) resource[0] : "btn";
            Object id = resource[0] instanceof String && resource.length > 1 ? resource[1] : resource[0];
            key += "/" + type + ":" + id;
        }
        return key;
    }

    private void attachPages(SystemResourceTreeNode menuNode, Long systemId, Long menuId, List<Page> pages,
                             Map<Long, List<Btn>> buttonsByPage, Map<Long, List<Column>> columnsByPage) {
        Map<Long, SystemResourceTreeNode> pageNodes = new LinkedHashMap<>();
        for (Page page : pages) {
            SystemResourceTreeNode pageNode = new SystemResourceTreeNode(scopeKey(systemId, menuId, page.getPageId()), page.getPageName(), "PAGE", false);
            for (Btn button : buttonsByPage.getOrDefault(page.getPageId(), List.of())) {
                pageNode.getChildren().add(new SystemResourceTreeNode(scopeKey(systemId, menuId, page.getPageId(), "btn", button.getBtnId()), button.getBtnName(), "BTN", false));
            }
            for (Column column : columnsByPage.getOrDefault(page.getPageId(), List.of())) {
                pageNode.getChildren().add(new SystemResourceTreeNode(scopeKey(systemId, menuId, page.getPageId(), "column", column.getColumnId()), column.getColumnName(), "COLUMN", false));
            }
            pageNodes.put(page.getPageId(), pageNode);
        }
        for (Page page : pages) {
            SystemResourceTreeNode pageNode = pageNodes.get(page.getPageId());
            SystemResourceTreeNode parent = pageNodes.get(page.getParentId());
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
        roleColumnMapper.deleteRoleColumnByRoleId(roleId);
        roleTenantMapper.deleteByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleByIds(Long[] roleIds) {
        for (Long roleId : roleIds) {
            checkRoleAllowed(new Role(roleId));
            checkRoleDataScope(roleId);
            Role role = selectRoleById(roleId);
            if (countUserRoleByRoleId(roleId) > 0) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        roleMenuMapper.deleteRoleMenu(roleIds);
        roleDeptMapper.deleteRoleDept(roleIds);
        roleSystemMapper.deleteRoleSystem(roleIds);
        rolePageMapper.deleteRolePage(roleIds);
        roleBtnMapper.deleteRoleBtn(roleIds);
        roleColumnMapper.deleteRoleColumn(roleIds);
        roleTenantMapper.deleteByRoleIds(roleIds);
        return roleMapper.deleteRoleByIds(roleIds);
    }

    @Override
    public int deleteAuthUser(UserRole userRole) {
        return userRoleMapper.deleteUserRoleInfo(userRole);
    }

    @Override
    public int deleteAuthUsers(Long roleId, Long[] userIds) {
        return userRoleMapper.deleteUserRoleInfos(roleId, userIds);
    }

    @Override
    public int insertAuthUsers(Long roleId, Long[] userIds) {
        List<UserRole> list = new ArrayList<>();
        for (Long userId : userIds) {
            UserRole ur = new UserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        return userRoleMapper.batchUserRole(list);
    }
}
