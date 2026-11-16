package com.hk.system.permission.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.permission.domain.dto.RoleDTO;
import com.hk.system.api.permission.domain.vo.RoleVO;
import com.hk.system.permission.convert.RoleConvert;
import com.hk.system.resource.domain.Btn;
import com.hk.system.resource.domain.Column;
import com.hk.system.resource.domain.Menu;
import com.hk.system.resource.domain.MenuPage;
import com.hk.system.resource.domain.Page;
import com.hk.system.permission.domain.Role;
import com.hk.system.permission.domain.RoleBtn;
import com.hk.system.permission.domain.RoleColumn;
import com.hk.system.permission.domain.RoleDept;
import com.hk.system.permission.domain.RoleMenu;
import com.hk.system.permission.domain.RolePage;
import com.hk.system.permission.domain.RoleSystem;
import com.hk.system.permission.domain.RoleTenant;
import com.hk.system.resource.domain.SystemMenu;
import com.hk.system.user.domain.UserRole;
import com.hk.system.resource.domain.System;
import com.hk.system.permission.domain.vo.RoleResourceTree;
import com.hk.system.permission.domain.vo.SystemResourceTreeNode;
import com.hk.system.resource.mapper.BtnMapper;
import com.hk.system.resource.mapper.ColumnMapper;
import com.hk.system.resource.mapper.MenuMapper;
import com.hk.system.resource.mapper.MenuPageMapper;
import com.hk.system.resource.mapper.PageMapper;
import com.hk.system.permission.mapper.RoleBtnMapper;
import com.hk.system.permission.mapper.RoleColumnMapper;
import com.hk.system.permission.mapper.RoleDeptMapper;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.permission.mapper.RoleMenuMapper;
import com.hk.system.permission.mapper.RolePageMapper;
import com.hk.system.permission.mapper.RoleSystemMapper;
import com.hk.system.permission.mapper.RoleTenantMapper;
import com.hk.system.resource.mapper.SystemMapper;
import com.hk.system.resource.mapper.SystemMenuMapper;
import com.hk.system.tenant.mapper.TenantMapper;
import com.hk.system.user.mapper.UserRoleMapper;
import com.hk.system.permission.service.IDataScopeService;
import com.hk.system.permission.service.IRoleService;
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
public class RoleServiceImpl extends BaseServiceImpl<RoleMapper, Role, RoleVO> implements IRoleService {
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

    @Resource
    private RoleTenantMapper roleTenantMapper;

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

    @Resource
    private IDataScopeService dataScopeService;

    @Override
    public List<Role> selectRoleList(RoleDTO role) {
        return queryWithDataPermission(role != null && role.isSkipDataPermission(), "selectRoleList",
                () -> roleMapper.selectRoleList(role));
    }

    @Override
    public List<RoleDTO> selectRolesByUserId(Long userId) {
        List<Role> userRoles = roleMapper.selectRolePermissionByUserId(userId);
        List<RoleDTO> roles = roleConvert.toDtoList(selectRoleAll());
        for (RoleDTO role : roles) {
            for (Role userRole : userRoles) {
                if (role.getId().longValue() == userRole.getId().longValue()) {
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
        return roleMapper.selectRoleList(new RoleDTO());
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
        List<System> systems = systemMapper.selectSystemAll().stream()
                .sorted(Comparator.comparing(System::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(System::getId))
                .toList();
        List<Menu> menus = menuMapper.selectMenuList(new com.hk.system.resource.domain.dto.MenuDTO());
        List<Page> pages = pageMapper.selectPageAll();
        List<Btn> buttons = btnMapper.selectBtnAll();
        List<Column> columns = columnMapper.selectColumnAll();
        List<SystemMenu> systemMenus = systemMenuMapper.selectSystemMenuAll();
        List<MenuPage> menuPages = menuPageMapper.selectMenuPageList(new MenuPage());

        Map<Long, Menu> menuById = menus.stream()
                .collect(Collectors.toMap(Menu::getId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Map<Long, Page> pageById = pages.stream()
                .collect(Collectors.toMap(Page::getId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Map<Long, List<MenuPage>> menuPagesByMenu = menuPages.stream()
                .filter(item -> item.getMenuId() != null && item.getPageId() != null)
                .collect(Collectors.groupingBy(MenuPage::getMenuId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<Long>> menuIdsBySystem = systemMenus.stream().collect(Collectors.groupingBy(
                SystemMenu::getSystemId, LinkedHashMap::new,
                Collectors.mapping(SystemMenu::getMenuId, Collectors.toList())));
        Map<Long, List<Btn>> buttonsByPage = buttons.stream()
                .filter(item -> item.getPageId() != null && CommonStatus.ENABLED.getCode().equals(item.getStatus()))
                .sorted(Comparator.comparing(Btn::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Btn::getId))
                .collect(Collectors.groupingBy(Btn::getPageId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<Column>> columnsByPage = columns.stream()
                .filter(item -> item.getPageId() != null)
                .sorted(Comparator.comparing(Column::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Column::getId))
                .collect(Collectors.groupingBy(Column::getPageId, LinkedHashMap::new, Collectors.toList()));

        List<SystemResourceTreeNode> roots = new ArrayList<>();
        for (System system : systems) {
            SystemResourceTreeNode systemNode = new SystemResourceTreeNode("system:" + system.getId(),
                    system.getSystemName(), "SYSTEM", false);
            List<Menu> scopedMenus = menuIdsBySystem.getOrDefault(system.getId(), List.of()).stream()
                    .distinct().map(menuById::get).filter(Objects::nonNull)
                    .sorted(Comparator.comparing(Menu::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                            .thenComparing(Menu::getId))
                    .toList();
            Map<Long, SystemResourceTreeNode> menuNodes = new LinkedHashMap<>();
            for (Menu menu : scopedMenus) {
                menuNodes.put(menu.getId(), new SystemResourceTreeNode(
                        scopeKey(system.getId(), menu.getId()), menu.getMenuName(), "MENU", false));
            }
            for (Menu menu : scopedMenus) {
                Long menuId = menu.getId();
                SystemResourceTreeNode menuNode = menuNodes.get(menuId);
                List<Page> scopedPages = menuPagesByMenu.getOrDefault(menuId, List.of()).stream()
                        .map(item -> pageById.get(item.getPageId()))
                        .filter(Objects::nonNull)
                        .sorted(Comparator.comparing(Page::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                                .thenComparing(Page::getId))
                        .toList();
                Map<Long, SystemResourceTreeNode> pageNodes = new LinkedHashMap<>();
                for (Page page : scopedPages) {
                    SystemResourceTreeNode pageNode = new SystemResourceTreeNode(scopeKey(system.getId(), menuId, page.getId()), page.getPageName(), "PAGE", false);
                    for (Btn button : buttonsByPage.getOrDefault(page.getId(), List.of())) {
                        pageNode.getChildren().add(new SystemResourceTreeNode(scopeKey(system.getId(), menuId, page.getId(), "btn", button.getId()), button.getBtnName(), "BTN", false));
                    }
                    for (Column column : columnsByPage.getOrDefault(page.getId(), List.of())) {
                        pageNode.getChildren().add(new SystemResourceTreeNode(scopeKey(system.getId(), menuId, page.getId(), "column", column.getId()), column.getColumnName(), "COLUMN", false));
                    }
                    pageNodes.put(page.getId(), pageNode);
                }
                for (Page page : scopedPages) {
                    SystemResourceTreeNode pageNode = pageNodes.get(page.getId());
                    SystemResourceTreeNode parent = pageNodes.get(page.getParentId());
                    if (parent == null) {
                        menuNode.getChildren().add(pageNode);
                    } else {
                        parent.getChildren().add(pageNode);
                    }
                }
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
                                        "btn", button.getId()))))
                .collect(Collectors.toSet());
        Set<String> validColumnKeys = systemMenus.stream()
                .flatMap(systemMenu -> menuPagesByMenu.getOrDefault(systemMenu.getMenuId(), List.of()).stream()
                        .flatMap(item -> columnsByPage.getOrDefault(item.getPageId(), List.of()).stream()
                                .map(column -> scopeKey(systemMenu.getSystemId(), systemMenu.getMenuId(), item.getPageId(),
                                        "column", column.getId()))))
                .collect(Collectors.toSet());
        Set<Long> validSystemIds = systems.stream().map(System::getId).collect(Collectors.toSet());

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

    /**
     * 仅根据角色名称校验唯一性，不排除当前记录。
     *
     * @param roleName 角色名称
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkRoleNameUnique(String roleName) {
        return roleMapper.checkRoleNameUnique(roleName) == null;
    }

    /**
     * 仅根据角色权限字符校验唯一性，不排除当前记录。
     *
     * @param roleKey 角色权限字符
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkRoleKeyUnique(String roleKey) {
        return roleMapper.checkRoleKeyUnique(roleKey) == null;
    }

    @Override
    public void checkRoleAllowed(Role role) {
        if (StringUtils.isNotNull(role.getId()) && role.isAdmin()) {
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
            List<Role> roles = BatchQueryUtils.query(ids, roleMapper::selectRoleListByIds);
            Set<Long> accessibleIds = roles.stream().map(Role::getId).collect(Collectors.toSet());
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
        role.setId(entity.getId());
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
    @Transactional(rollbackFor = Exception.class)
    public int updateRoleStatus(Role role) {
        return roleMapper.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int authDataScope(RoleDTO role) {
        roleMapper.updateById(roleConvert.toEntity(role));
        roleDeptMapper.deleteRoleDeptByRoleId(role.getId());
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
        if (role.getId() == null) {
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
            rm.setRoleId(role.getId());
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
            rd.setRoleId(role.getId());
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
            rs.setRoleId(role.getId());
            rs.setSystemId(systemId);
            list.add(rs);
        }
        if (!list.isEmpty()) {
            rows = roleSystemMapper.batchRoleSystem(list);
        }
        return rows;
    }

    /**
     * 全量替换角色的系统及上下文资源权限。
     *
     * @param role 角色授权信息
     */
    private void replaceRoleResources(RoleDTO role) {
        Long roleId = role.getId();
        boolean contextualResources = role.getResourceGrants() != null && !role.getResourceGrants().isEmpty();
        if (contextualResources) {
            Set<String> validMenus = systemMenuMapper.selectSystemMenuAll().stream()
                    .map(item -> item.getSystemId() + ":" + item.getMenuId()).collect(Collectors.toSet());
            List<MenuPage> menuPages = menuPageMapper.selectMenuPageList(new MenuPage());
            Set<String> validMenuPages = menuPages.stream()
                    .map(item -> item.getMenuId() + ":" + item.getPageId()).collect(Collectors.toSet());
            Map<Long, List<Long>> buttonIdsByPage = btnMapper.selectBtnAll().stream()
                    .filter(item -> item.getPageId() != null && CommonStatus.ENABLED.getCode().equals(item.getStatus()))
                    .collect(Collectors.groupingBy(Btn::getPageId, LinkedHashMap::new,
                            Collectors.mapping(Btn::getId, Collectors.toList())));
            Set<String> validButtons = menuPages.stream()
                    .flatMap(item -> buttonIdsByPage.getOrDefault(item.getPageId(), List.of()).stream()
                            .map(btnId -> item.getMenuId() + ":" + item.getPageId() + ":" + btnId))
                    .collect(Collectors.toSet());
            Set<String> validColumns = columnMapper.selectColumnAll().stream()
                    .filter(item -> item.getPageId() != null)
                    .map(item -> item.getPageId() + ":" + item.getId())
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
        roleSystemMapper.deleteRoleSystemByRoleId(roleId);
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        rolePageMapper.deleteRolePageByRoleId(roleId);
        roleBtnMapper.deleteRoleBtnByRoleId(roleId);
        roleColumnMapper.deleteRoleColumnByRoleId(roleId);
        if (contextualResources) {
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
                    item.setRoleId(role.getId());
                    item.setSystemId(systemId);
                    systems.add(item);
                }
                if (menuKeys.add(systemId + ":" + menuId)) {
                    RoleMenu item = new RoleMenu();
                    item.setRoleId(role.getId());
                    item.setSystemId(systemId);
                    item.setMenuId(menuId);
                    menus.add(item);
                }
                if (pageId == null) {
                    continue;
                }
                if (pageKeys.add(systemId + ":" + menuId + ":" + pageId)) {
                    RolePage item = new RolePage();
                    item.setRoleId(role.getId());
                    item.setSystemId(systemId);
                    item.setMenuId(menuId);
                    item.setPageId(pageId);
                    pages.add(item);
                }
                for (Long btnId : distinctIds(grant.getBtnIds() == null ? null : grant.getBtnIds().toArray(new Long[0]))) {
                    String key = systemId + ":" + menuId + ":" + pageId + ":" + btnId;
                    if (buttonKeys.add(key)) {
                        RoleBtn item = new RoleBtn();
                        item.setRoleId(role.getId());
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
                        item.setRoleId(role.getId());
                        item.setSystemId(systemId);
                        item.setMenuId(menuId);
                        item.setPageId(pageId);
                        item.setColumnId(columnId);
                        columns.add(item);
                    }
                }
            }
            if (!systems.isEmpty()) {
                roleSystemMapper.batchRoleSystem(systems);
            }
            if (!menus.isEmpty()) {
                roleMenuMapper.batchRoleMenu(menus);
            }
            if (!pages.isEmpty()) {
                rolePageMapper.batchRolePage(pages);
            }
            if (!buttons.isEmpty()) {
                roleBtnMapper.batchRoleBtn(buttons);
            }
            if (!columns.isEmpty()) {
                roleColumnMapper.batchRoleColumn(columns);
            }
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
            if (!menus.isEmpty()) {
                roleMenuMapper.batchRoleMenu(menus);
            }
        }
    }

    /**
     * 原子替换角色允许访问的租户集合。
     *
     * @param role 角色授权信息
     */
    private void replaceRoleTenants(RoleDTO role) {
        roleTenantMapper.deleteByRoleId(role.getId());
        List<Long> tenantIds = distinctIds(role.getTenantIds());
        if (!tenantIds.isEmpty() && tenantMapper.selectByIds(tenantIds).size() != tenantIds.size()) {
            throw new ServiceException("提交的租户权限包含不存在的租户");
        }
        List<RoleTenant> relations = tenantIds.stream().map(tenantId -> {
            RoleTenant relation = new RoleTenant();
            relation.setRoleId(role.getId());
            relation.setTenantId(tenantId);
            return relation;
        }).toList();
        if (!relations.isEmpty()) {
            roleTenantMapper.batchInsert(relations);
        }
    }

    private List<Long> distinctIds(Long[] ids) {
        if (ids == null) {
            return List.of();
        }
        return Arrays.stream(ids).filter(StringUtils::isNotNull).distinct().toList();
    }

    private String scopeKey(Long systemId, Long menuId) {
        return "system:" + systemId + "/menu:" + menuId;
    }

    private String scopeKey(Long systemId, Long menuId, Long pageId, Object... resource) {
        String key = scopeKey(systemId, menuId);
        if (pageId != null) {
            key += "/page:" + pageId;
        }
        if (resource.length > 0) {
            String type = resource[0] instanceof String ? (String) resource[0] : "btn";
            Object id = resource[0] instanceof String && resource.length > 1 ? resource[1] : resource[0];
            key += "/" + type + ":" + id;
        }
        return key;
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
        dataScopeService.deleteByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleByIds(Long[] roleIds) {
        checkRoleDataScope(roleIds);
        List<Long> ids = Arrays.asList(roleIds);
        List<Role> roles = BatchQueryUtils.query(ids, batch -> roleMapper.selectList(
                Wrappers.<Role>lambdaQuery().in(Role::getId, batch)));
        Set<Long> assigned = new HashSet<>(BatchQueryUtils.query(ids, userRoleMapper::selectAssignedRoleIds));
        for (Long roleId : roleIds) {
            checkRoleAllowed(new Role(roleId));
        }
        for (Role role : roles) {
            if (assigned.contains(role.getId())) {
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
        dataScopeService.deleteByRoleIds(ids);
        return roleMapper.deleteRoleByIds(roleIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteAuthUser(UserRole userRole) {
        return userRoleMapper.deleteUserRoleInfo(userRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteAuthUsers(Long roleId, Long[] userIds) {
        return userRoleMapper.deleteUserRoleInfos(roleId, userIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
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
