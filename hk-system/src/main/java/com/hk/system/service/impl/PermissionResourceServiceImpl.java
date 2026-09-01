package com.hk.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.constant.UserConstants;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.domain.Btn;
import com.hk.system.domain.Column;
import com.hk.system.domain.Menu;
import com.hk.system.domain.MenuPage;
import com.hk.system.domain.Page;
import com.hk.system.domain.Role;
import com.hk.system.domain.RoleBtn;
import com.hk.system.domain.RoleColumn;
import com.hk.system.domain.RoleMenu;
import com.hk.system.domain.RolePage;
import com.hk.system.domain.RoleSystem;
import com.hk.system.domain.SystemMenu;
import com.hk.system.domain.User;
import com.hk.system.mapper.BtnMapper;
import com.hk.system.mapper.ColumnMapper;
import com.hk.system.mapper.MenuMapper;
import com.hk.system.mapper.MenuPageMapper;
import com.hk.system.mapper.PageMapper;
import com.hk.system.mapper.RoleBtnMapper;
import com.hk.system.mapper.RoleColumnMapper;
import com.hk.system.mapper.RoleMapper;
import com.hk.system.mapper.RoleMenuMapper;
import com.hk.system.mapper.RolePageMapper;
import com.hk.system.mapper.RoleSystemMapper;
import com.hk.system.mapper.SystemMapper;
import com.hk.system.mapper.SystemMenuMapper;
import com.hk.system.service.IPermissionResourceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 登录会话权限资源快照构建服务。
 *
 * @author hk
 * @date 2026-08-26 16:30:00
 */
@Service
public class PermissionResourceServiceImpl implements IPermissionResourceService {

    /**
     * 系统管理平台类型。
     */
    private static final String SYSTEM_MANAGEMENT_TYPE = "0";
    /**
     * 业务平台类型。
     */
    private static final String BUSINESS_PLATFORM_TYPE = "1";
    /**
     * 系统排序规则。
     */
    private static final Comparator<com.hk.system.domain.System> SYSTEM_ORDER = Comparator
            .comparing(com.hk.system.domain.System::getOrderNum,
                    Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(com.hk.system.domain.System::getSystemId);
    /**
     * 菜单排序规则。
     */
    private static final Comparator<Menu> MENU_ORDER = Comparator
            .comparing(Menu::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Menu::getMenuId);
    /**
     * 页面排序规则。
     */
    private static final Comparator<Page> PAGE_ORDER = Comparator
            .comparing(Page::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Page::getPageId);
    @Resource
    private SystemMapper systemMapper;
    @Resource
    private SystemMenuMapper systemMenuMapper;
    @Resource
    private MenuMapper menuMapper;
    @Resource
    private MenuPageMapper menuPageMapper;
    @Resource
    private PageMapper pageMapper;
    @Resource
    private BtnMapper btnMapper;
    @Resource
    private ColumnMapper columnMapper;
    @Resource
    private RoleMapper roleMapper;
    @Resource
    private RoleSystemMapper roleSystemMapper;
    @Resource
    private RoleMenuMapper roleMenuMapper;
    @Resource
    private RolePageMapper rolePageMapper;
    @Resource
    private RoleBtnMapper roleBtnMapper;
    @Resource
    private RoleColumnMapper roleColumnMapper;

    /**
     * 通过单表批量查询逐级加载并组装用户权限资源树。
     *
     * @param user 登录用户
     * @return 用户权限资源树
     */
    @Override
    public PermissionResource getResource(User user) {
        boolean allAccess = user.isAdmin();
        ResourceGrants grants = allAccess ? ResourceGrants.empty() : loadGrants(user.getUserId());
        List<com.hk.system.domain.System> systems = loadSystems(user, allAccess, grants.systemIds());
        PermissionResource result = new PermissionResource();
        if (systems.isEmpty()) {
            return result;
        }

        List<SystemMenu> systemMenus = systemMenuMapper.selectBySystemIds(
                        systems.stream().map(com.hk.system.domain.System::getSystemId).toList()).stream()
                .filter(item -> allAccess || grants.menuKeys().contains(menuKey(item)))
                .toList();
        Map<Long, Menu> menus = loadMenus(systemMenus);
        systemMenus = systemMenus.stream().filter(item -> menus.containsKey(item.getMenuId())).toList();

        Set<PageKey> pageKeys = loadPageKeys(systemMenus, allAccess, grants.pageKeys());
        Map<Long, Page> pages = loadPages(pageKeys);
        pageKeys.removeIf(key -> !pages.containsKey(key.pageId()));

        Set<Long> pageIds = pageKeys.stream().map(PageKey::pageId)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, List<Btn>> definedButtons = loadButtons(pageIds);
        Map<Long, List<Column>> definedColumns = loadColumns(pageIds);
        Map<PageKey, List<Btn>> buttons = filterButtons(pageKeys, definedButtons, allAccess, grants.buttonKeys());
        Map<PageKey, List<Column>> columns = filterColumns(pageKeys, definedColumns, allAccess, grants.columnKeys());

        Map<Long, List<Menu>> menusBySystem = groupMenus(systemMenus, menus);
        Map<MenuKey, List<Page>> pagesByMenu = groupPages(pageKeys, pages);
        for (com.hk.system.domain.System entity : systems) {
            PermissionResource.SystemResource system = toSystem(entity);
            system.getMenus().addAll(buildMenuTree(entity.getSystemId(),
                    menusBySystem.getOrDefault(entity.getSystemId(), List.of()),
                    pagesByMenu, buttons, columns, definedColumns));
            result.getSystems().add(system);
        }
        return result;
    }

    /**
     * 一次性加载用户全部有效角色的授权关系。
     *
     * @param userId 用户标识
     * @return 用户授权关系
     */
    private ResourceGrants loadGrants(Long userId) {
        List<Long> roleIds = roleMapper.selectRolePermissionByUserId(userId).stream()
                .filter(role -> UserConstants.ROLE_NORMAL.equals(role.getStatus()))
                .map(Role::getRoleId).distinct().toList();
        if (roleIds.isEmpty()) {
            return ResourceGrants.empty();
        }
        Set<Long> systemIds = roleSystemMapper.selectByRoleIds(roleIds).stream()
                .map(RoleSystem::getSystemId).collect(Collectors.toSet());
        Set<MenuKey> menuKeys = roleMenuMapper.selectByRoleIds(roleIds).stream()
                .map(this::menuKey).collect(Collectors.toSet());
        Set<PageKey> pageKeys = rolePageMapper.selectByRoleIds(roleIds).stream()
                .map(this::pageKey).collect(Collectors.toSet());
        Set<ButtonKey> buttonKeys = roleBtnMapper.selectByRoleIds(roleIds).stream()
                .map(this::buttonKey).collect(Collectors.toSet());
        Set<ColumnKey> columnKeys = roleColumnMapper.selectByRoleIds(roleIds).stream()
                .map(this::columnKey).collect(Collectors.toSet());
        return new ResourceGrants(systemIds, menuKeys, pageKeys, buttonKeys, columnKeys);
    }

    /**
     * 加载用户类型匹配的启用系统。
     *
     * @param user      登录用户
     * @param allAccess 是否拥有全部权限
     * @param systemIds 已授权系统标识
     * @return 系统集合
     */
    private List<com.hk.system.domain.System> loadSystems(User user, boolean allAccess, Set<Long> systemIds) {
        List<com.hk.system.domain.System> systems;
        if (allAccess) {
            systems = systemMapper.selectSystemAll();
        } else if (systemIds.isEmpty()) {
            return List.of();
        } else {
            systems = systemMapper.selectByIds(systemIds);
        }
        String systemType = UserConstants.SYSTEM_PLATFORM_USER.equals(user.getUserType())
                ? SYSTEM_MANAGEMENT_TYPE : BUSINESS_PLATFORM_TYPE;
        return systems.stream()
                .filter(item -> UserConstants.NORMAL.equals(item.getStatus()))
                .filter(item -> systemType.equals(item.getSystemType()))
                .sorted(SYSTEM_ORDER).toList();
    }

    /**
     * 加载系统菜单关系引用的启用菜单。
     *
     * @param relations 系统菜单关系
     * @return 菜单实体映射
     */
    private Map<Long, Menu> loadMenus(List<SystemMenu> relations) {
        Set<Long> ids = relations.stream().map(SystemMenu::getMenuId).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return menuMapper.selectByIds(ids).stream()
                .filter(item -> UserConstants.NORMAL.equals(item.getStatus()))
                .collect(Collectors.toMap(Menu::getMenuId, Function.identity()));
    }

    /**
     * 加载菜单页面关系并生成页面上下文。
     *
     * @param systemMenus 系统菜单关系
     * @param allAccess   是否拥有全部权限
     * @param grantedKeys 已授权页面上下文
     * @return 页面上下文集合
     */
    private Set<PageKey> loadPageKeys(List<SystemMenu> systemMenus, boolean allAccess, Set<PageKey> grantedKeys) {
        if (systemMenus.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<Long> menuIds = systemMenus.stream().map(SystemMenu::getMenuId).distinct().toList();
        Map<Long, List<MenuPage>> byMenu = menuPageMapper.selectByMenuIds(menuIds).stream()
                .collect(Collectors.groupingBy(MenuPage::getMenuId));
        Set<PageKey> result = new LinkedHashSet<>();
        for (SystemMenu systemMenu : systemMenus) {
            for (MenuPage relation : byMenu.getOrDefault(systemMenu.getMenuId(), List.of())) {
                PageKey key = new PageKey(systemMenu.getSystemId(), systemMenu.getMenuId(), relation.getPageId());
                if (allAccess || grantedKeys.contains(key)) {
                    result.add(key);
                }
            }
        }
        return result;
    }

    /**
     * 加载页面上下文引用的启用页面。
     *
     * @param keys 页面上下文
     * @return 页面实体映射
     */
    private Map<Long, Page> loadPages(Set<PageKey> keys) {
        Set<Long> ids = keys.stream().map(PageKey::pageId).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return pageMapper.selectByIds(ids).stream()
                .filter(item -> UserConstants.NORMAL.equals(item.getStatus()))
                .collect(Collectors.toMap(Page::getPageId, Function.identity()));
    }

    /**
     * 批量加载页面固定按钮。
     *
     * @param pageIds 页面标识集合
     * @return 页面按钮映射
     */
    private Map<Long, List<Btn>> loadButtons(Set<Long> pageIds) {
        if (pageIds.isEmpty()) {
            return Map.of();
        }
        return btnMapper.selectList(new LambdaQueryWrapper<Btn>()
                        .in(Btn::getPageId, pageIds).eq(Btn::getStatus, UserConstants.NORMAL)).stream()
                .sorted(Comparator.comparing(Btn::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Btn::getBtnId))
                .collect(Collectors.groupingBy(Btn::getPageId, LinkedHashMap::new, Collectors.toList()));
    }

    /**
     * 批量加载页面固定列。
     *
     * @param pageIds 页面标识集合
     * @return 页面列映射
     */
    private Map<Long, List<Column>> loadColumns(Set<Long> pageIds) {
        if (pageIds.isEmpty()) {
            return Map.of();
        }
        return columnMapper.selectList(new LambdaQueryWrapper<Column>()
                        .in(Column::getPageId, pageIds).eq(Column::getStatus, UserConstants.NORMAL)).stream()
                .sorted(Comparator.comparing(Column::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Column::getColumnId))
                .collect(Collectors.groupingBy(Column::getPageId, LinkedHashMap::new, Collectors.toList()));
    }

    /**
     * 按完整页面上下文过滤按钮授权。
     *
     * @param pageKeys    页面上下文
     * @param definitions 按钮定义
     * @param allAccess   是否拥有全部权限
     * @param grantedKeys 已授权按钮上下文
     * @return 页面上下文按钮映射
     */
    private Map<PageKey, List<Btn>> filterButtons(Set<PageKey> pageKeys, Map<Long, List<Btn>> definitions,
                                                  boolean allAccess, Set<ButtonKey> grantedKeys) {
        Map<PageKey, List<Btn>> result = new LinkedHashMap<>();
        for (PageKey pageKey : pageKeys) {
            result.put(pageKey, definitions.getOrDefault(pageKey.pageId(), List.of()).stream()
                    .filter(btn -> allAccess || grantedKeys.contains(new ButtonKey(
                            pageKey.systemId(), pageKey.menuId(), pageKey.pageId(), btn.getBtnId())))
                    .toList());
        }
        return result;
    }

    /**
     * 按完整页面上下文过滤列授权。
     *
     * @param pageKeys    页面上下文
     * @param definitions 列定义
     * @param allAccess   是否拥有全部权限
     * @param grantedKeys 已授权列上下文
     * @return 页面上下文列映射
     */
    private Map<PageKey, List<Column>> filterColumns(Set<PageKey> pageKeys,
                                                     Map<Long, List<Column>> definitions,
                                                     boolean allAccess, Set<ColumnKey> grantedKeys) {
        Map<PageKey, List<Column>> result = new LinkedHashMap<>();
        for (PageKey pageKey : pageKeys) {
            result.put(pageKey, definitions.getOrDefault(pageKey.pageId(), List.of()).stream()
                    .filter(column -> allAccess || grantedKeys.contains(new ColumnKey(
                            pageKey.systemId(), pageKey.menuId(), pageKey.pageId(), column.getColumnId())))
                    .toList());
        }
        return result;
    }

    /**
     * 按系统分组菜单实体。
     *
     * @param relations 系统菜单关系
     * @param menus     菜单实体映射
     * @return 系统菜单分组
     */
    private Map<Long, List<Menu>> groupMenus(List<SystemMenu> relations, Map<Long, Menu> menus) {
        return relations.stream().collect(Collectors.groupingBy(SystemMenu::getSystemId, LinkedHashMap::new,
                Collectors.mapping(item -> menus.get(item.getMenuId()),
                        Collectors.collectingAndThen(Collectors.toList(), list -> list.stream()
                                .distinct().sorted(MENU_ORDER).toList()))));
    }

    /**
     * 按系统菜单上下文分组页面实体。
     *
     * @param keys  页面上下文
     * @param pages 页面实体映射
     * @return 菜单页面分组
     */
    private Map<MenuKey, List<Page>> groupPages(Set<PageKey> keys, Map<Long, Page> pages) {
        return keys.stream().collect(Collectors.groupingBy(
                key -> new MenuKey(key.systemId(), key.menuId()), LinkedHashMap::new,
                Collectors.mapping(key -> pages.get(key.pageId()),
                        Collectors.collectingAndThen(Collectors.toList(), list -> list.stream()
                                .distinct().sorted(PAGE_ORDER).toList()))));
    }

    /**
     * 组装菜单层级。
     *
     * @param systemId       系统标识
     * @param menus          菜单实体
     * @param pagesByMenu    页面分组
     * @param buttons        按钮权限分组
     * @param columns        列权限分组
     * @param definedColumns 固定列定义
     * @return 顶层菜单集合
     */
    private List<PermissionResource.MenuResource> buildMenuTree(
            Long systemId, List<Menu> menus, Map<MenuKey, List<Page>> pagesByMenu,
            Map<PageKey, List<Btn>> buttons, Map<PageKey, List<Column>> columns,
            Map<Long, List<Column>> definedColumns) {
        Map<Long, PermissionResource.MenuResource> resources = menus.stream().collect(Collectors.toMap(
                Menu::getMenuId, this::toMenu, (left, right) -> left, LinkedHashMap::new));
        List<PermissionResource.MenuResource> roots = new ArrayList<>();
        for (Menu entity : menus) {
            PermissionResource.MenuResource resource = resources.get(entity.getMenuId());
            resource.getPages().addAll(buildPageTree(systemId, entity.getMenuId(),
                    pagesByMenu.getOrDefault(new MenuKey(systemId, entity.getMenuId()), List.of()),
                    buttons, columns, definedColumns));
            PermissionResource.MenuResource parent = resources.get(entity.getParentId());
            if (parent == null) {
                roots.add(resource);
            } else {
                parent.getChildren().add(resource);
            }
        }
        return roots;
    }

    /**
     * 组装页面层级及按钮、列权限。
     *
     * @param systemId       系统标识
     * @param menuId         菜单标识
     * @param pages          页面实体
     * @param buttons        按钮权限分组
     * @param columns        列权限分组
     * @param definedColumns 固定列定义
     * @return 顶层页面集合
     */
    private List<PermissionResource.PageResource> buildPageTree(
            Long systemId, Long menuId, List<Page> pages, Map<PageKey, List<Btn>> buttons,
            Map<PageKey, List<Column>> columns, Map<Long, List<Column>> definedColumns) {
        Map<Long, PermissionResource.PageResource> resources = pages.stream().collect(Collectors.toMap(
                Page::getPageId, this::toPage, (left, right) -> left, LinkedHashMap::new));
        List<PermissionResource.PageResource> roots = new ArrayList<>();
        for (Page entity : pages) {
            PermissionResource.PageResource resource = resources.get(entity.getPageId());
            PageKey key = new PageKey(systemId, menuId, entity.getPageId());
            resource.setColumnPermissionConfigured(!definedColumns
                    .getOrDefault(entity.getPageId(), List.of()).isEmpty());
            buttons.getOrDefault(key, List.of()).stream().map(this::toButton)
                    .forEach(resource.getBtns()::add);
            columns.getOrDefault(key, List.of()).stream().map(this::toColumn)
                    .forEach(resource.getColumns()::add);
            PermissionResource.PageResource parent = resources.get(entity.getParentId());
            if (parent == null) {
                roots.add(resource);
            } else {
                parent.getChildren().add(resource);
            }
        }
        return roots;
    }

    /**
     * 转换系统实体。
     *
     * @param entity 系统实体
     * @return 系统资源
     */
    private PermissionResource.SystemResource toSystem(com.hk.system.domain.System entity) {
        PermissionResource.SystemResource resource = new PermissionResource.SystemResource();
        resource.setSystemId(entity.getSystemId());
        resource.setCode(entity.getSystemCode());
        resource.setName(entity.getSystemName());
        resource.setSystemType(entity.getSystemType());
        resource.setIcon(entity.getIcon());
        resource.setPath(entity.getPath());
        resource.setOrderNum(entity.getOrderNum());
        return resource;
    }

    /**
     * 转换菜单实体。
     *
     * @param entity 菜单实体
     * @return 菜单资源
     */
    private PermissionResource.MenuResource toMenu(Menu entity) {
        PermissionResource.MenuResource resource = new PermissionResource.MenuResource();
        resource.setMenuId(entity.getMenuId());
        resource.setName(entity.getMenuName());
        resource.setParentId(entity.getParentId());
        resource.setOrderNum(entity.getOrderNum());
        resource.setPath(entity.getPath());
        resource.setIcon(entity.getIcon());
        return resource;
    }

    /**
     * 转换页面实体。
     *
     * @param entity 页面实体
     * @return 页面资源
     */
    private PermissionResource.PageResource toPage(Page entity) {
        PermissionResource.PageResource resource = new PermissionResource.PageResource();
        resource.setPageId(entity.getPageId());
        resource.setName(entity.getPageName());
        resource.setParentId(entity.getParentId());
        resource.setOrderNum(entity.getOrderNum());
        resource.setPath(entity.getPath());
        resource.setComponent(entity.getComponent());
        resource.setRouteName(entity.getRouteName());
        resource.setIcon(entity.getIcon());
        return resource;
    }

    /**
     * 转换按钮实体。
     *
     * @param entity 按钮实体
     * @return 按钮资源
     */
    private PermissionResource.BtnResource toButton(Btn entity) {
        PermissionResource.BtnResource resource = new PermissionResource.BtnResource();
        resource.setBtnId(entity.getBtnId());
        resource.setName(entity.getBtnName());
        resource.setOrderNum(entity.getOrderNum());
        return resource;
    }

    /**
     * 转换列实体。
     *
     * @param entity 列实体
     * @return 列资源
     */
    private PermissionResource.ColumnResource toColumn(Column entity) {
        PermissionResource.ColumnResource resource = new PermissionResource.ColumnResource();
        resource.setColumnId(entity.getColumnId());
        resource.setParentId(entity.getParentId());
        resource.setCode(entity.getColumnCode());
        resource.setName(entity.getColumnName());
        resource.setDataType(entity.getDataType());
        resource.setDataSource(entity.getDataSource());
        resource.setDataSourceParams(entity.getDataSourceParams());
        resource.setOrderNum(entity.getOrderNum());
        return resource;
    }

    /**
     * 转换系统菜单关系键。
     *
     * @param value 系统菜单关系
     * @return 菜单上下文键
     */
    private MenuKey menuKey(SystemMenu value) {
        return new MenuKey(value.getSystemId(), value.getMenuId());
    }

    /**
     * 转换角色菜单授权键。
     *
     * @param value 角色菜单授权
     * @return 菜单上下文键
     */
    private MenuKey menuKey(RoleMenu value) {
        return new MenuKey(value.getSystemId(), value.getMenuId());
    }

    /**
     * 转换角色页面授权键。
     *
     * @param value 角色页面授权
     * @return 页面上下文键
     */
    private PageKey pageKey(RolePage value) {
        return new PageKey(value.getSystemId(), value.getMenuId(), value.getPageId());
    }

    /**
     * 转换角色按钮授权键。
     *
     * @param value 角色按钮授权
     * @return 按钮上下文键
     */
    private ButtonKey buttonKey(RoleBtn value) {
        return new ButtonKey(value.getSystemId(), value.getMenuId(), value.getPageId(), value.getBtnId());
    }

    /**
     * 转换角色列授权键。
     *
     * @param value 角色列授权
     * @return 列上下文键
     */
    private ColumnKey columnKey(RoleColumn value) {
        return new ColumnKey(value.getSystemId(), value.getMenuId(), value.getPageId(), value.getColumnId());
    }

    /**
     * 用户资源授权关系。
     *
     * @param systemIds  系统授权
     * @param menuKeys   菜单授权
     * @param pageKeys   页面授权
     * @param buttonKeys 按钮授权
     * @param columnKeys 列授权
     */
    private record ResourceGrants(Set<Long> systemIds, Set<MenuKey> menuKeys, Set<PageKey> pageKeys,
                                  Set<ButtonKey> buttonKeys, Set<ColumnKey> columnKeys) {
        /**
         * 创建空授权关系。
         *
         * @return 空授权关系
         */
        private static ResourceGrants empty() {
            return new ResourceGrants(Set.of(), Set.of(), Set.of(), Set.of(), Set.of());
        }
    }

    /**
     * 菜单授权上下文键。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     */
    private record MenuKey(Long systemId, Long menuId) {
    }

    /**
     * 页面授权上下文键。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param pageId   页面标识
     */
    private record PageKey(Long systemId, Long menuId, Long pageId) {
    }

    /**
     * 按钮授权上下文键。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param pageId   页面标识
     * @param buttonId 按钮标识
     */
    private record ButtonKey(Long systemId, Long menuId, Long pageId, Long buttonId) {
    }

    /**
     * 列授权上下文键。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param pageId   页面标识
     * @param columnId 列标识
     */
    private record ColumnKey(Long systemId, Long menuId, Long pageId, Long columnId) {
    }
}
