package com.hk.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.constant.UserConstants;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.domain.*;
import com.hk.system.domain.System;
import com.hk.system.mapper.*;
import com.hk.system.service.IPermissionResourceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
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
    private static final Comparator<System> SYSTEM_ORDER = Comparator
            .comparing(System::getOrderNum,
                    Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(System::getSystemId);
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
        ResourceGrants grants;
        if (allAccess) {
            grants = new ResourceGrants(Set.of(), Set.of(), Set.of(), Set.of(), Set.of());
        } else {
            List<Long> roleIds = roleMapper.selectRolePermissionByUserId(user.getUserId()).stream()
                    .filter(role -> UserConstants.ROLE_NORMAL.equals(role.getStatus()))
                    .map(Role::getRoleId).distinct().toList();
            if (roleIds.isEmpty()) {
                grants = new ResourceGrants(Set.of(), Set.of(), Set.of(), Set.of(), Set.of());
            } else {
                Set<Long> systemIds = roleSystemMapper.selectByRoleIds(roleIds).stream()
                        .map(RoleSystem::getSystemId).collect(Collectors.toSet());
                Set<MenuKey> menuKeys = roleMenuMapper.selectByRoleIds(roleIds).stream()
                        .map(value -> new MenuKey(value.getSystemId(), value.getMenuId())).collect(Collectors.toSet());
                Set<PageKey> grantedPages = rolePageMapper.selectByRoleIds(roleIds).stream()
                        .map(value -> new PageKey(value.getSystemId(), value.getMenuId(), value.getPageId()))
                        .collect(Collectors.toSet());
                Set<ButtonKey> buttonKeys = roleBtnMapper.selectByRoleIds(roleIds).stream()
                        .map(value -> new ButtonKey(value.getSystemId(), value.getMenuId(), value.getPageId(), value.getBtnId()))
                        .collect(Collectors.toSet());
                Set<ColumnKey> columnKeys = roleColumnMapper.selectByRoleIds(roleIds).stream()
                        .map(value -> new ColumnKey(value.getSystemId(), value.getMenuId(), value.getPageId(), value.getColumnId()))
                        .collect(Collectors.toSet());
                grants = new ResourceGrants(systemIds, menuKeys, grantedPages, buttonKeys, columnKeys);
            }
        }
        List<System> systems;
        if (allAccess) {
            systems = systemMapper.selectSystemAll();
        } else if (grants.systemIds().isEmpty()) {
            systems = List.of();
        } else {
            systems = systemMapper.selectByIds(grants.systemIds());
        }
        String systemType = UserConstants.SYSTEM_PLATFORM_USER.equals(user.getUserType())
                ? SYSTEM_MANAGEMENT_TYPE : BUSINESS_PLATFORM_TYPE;
        systems = systems.stream()
                .filter(item -> UserConstants.NORMAL.equals(item.getStatus()))
                .filter(item -> systemType.equals(item.getSystemType())).sorted(SYSTEM_ORDER).toList();
        PermissionResource result = new PermissionResource();
        if (systems.isEmpty()) {
            return result;
        }

        List<SystemMenu> systemMenus = systemMenuMapper.selectBySystemIds(
                        systems.stream().map(System::getSystemId).toList()).stream()
                .filter(item -> allAccess || grants.menuKeys().contains(new MenuKey(item.getSystemId(), item.getMenuId())))
                .toList();
        Set<Long> menuIds = systemMenus.stream().map(SystemMenu::getMenuId).collect(Collectors.toSet());
        Map<Long, Menu> menus = menuIds.isEmpty() ? Map.of() : menuMapper.selectByIds(menuIds).stream()
                .filter(item -> UserConstants.NORMAL.equals(item.getStatus()))
                .collect(Collectors.toMap(Menu::getMenuId, Function.identity()));
        systemMenus = systemMenus.stream().filter(item -> menus.containsKey(item.getMenuId())).toList();

        Set<PageKey> pageKeys = new LinkedHashSet<>();
        if (!systemMenus.isEmpty()) {
            List<Long> scopedMenuIds = systemMenus.stream().map(SystemMenu::getMenuId).distinct().toList();
            Map<Long, List<MenuPage>> byMenu = menuPageMapper.selectByMenuIds(scopedMenuIds).stream()
                    .collect(Collectors.groupingBy(MenuPage::getMenuId));
            for (SystemMenu systemMenu : systemMenus) {
                for (MenuPage relation : byMenu.getOrDefault(systemMenu.getMenuId(), List.of())) {
                    PageKey key = new PageKey(systemMenu.getSystemId(), systemMenu.getMenuId(), relation.getPageId());
                    if (allAccess || grants.pageKeys().contains(key)) {
                        pageKeys.add(key);
                    }
                }
            }
        }
        Set<Long> referencedPageIds = pageKeys.stream().map(PageKey::pageId).collect(Collectors.toSet());
        Map<Long, Page> pages = referencedPageIds.isEmpty() ? Map.of() : pageMapper.selectByIds(referencedPageIds).stream()
                .filter(item -> UserConstants.NORMAL.equals(item.getStatus()))
                .collect(Collectors.toMap(Page::getPageId, Function.identity()));
        pageKeys.removeIf(key -> !pages.containsKey(key.pageId()));

        Set<Long> pageIds = pageKeys.stream().map(PageKey::pageId)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, List<Btn>> definedButtons = pageIds.isEmpty() ? Map.of()
                : btnMapper.selectList(new LambdaQueryWrapper<Btn>()
                        .in(Btn::getPageId, pageIds).eq(Btn::getStatus, UserConstants.NORMAL)).stream()
                    .sorted(Comparator.comparing(Btn::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(Btn::getBtnId))
                    .collect(Collectors.groupingBy(Btn::getPageId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<Column>> definedColumns = pageIds.isEmpty() ? Map.of()
                : columnMapper.selectList(new LambdaQueryWrapper<Column>()
                        .in(Column::getPageId, pageIds).eq(Column::getStatus, UserConstants.NORMAL)).stream()
                    .sorted(Comparator.comparing(Column::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(Column::getColumnId))
                    .collect(Collectors.groupingBy(Column::getPageId, LinkedHashMap::new, Collectors.toList()));
        Map<PageKey, List<Btn>> buttons = new LinkedHashMap<>();
        for (PageKey pageKey : pageKeys) {
            buttons.put(pageKey, definedButtons.getOrDefault(pageKey.pageId(), List.of()).stream()
                    .filter(btn -> allAccess || grants.buttonKeys().contains(new ButtonKey(
                            pageKey.systemId(), pageKey.menuId(), pageKey.pageId(), btn.getBtnId())))
                    .toList());
        }
        Map<PageKey, List<Column>> columns = new LinkedHashMap<>();
        for (PageKey pageKey : pageKeys) {
            columns.put(pageKey, definedColumns.getOrDefault(pageKey.pageId(), List.of()).stream()
                    .filter(column -> allAccess || grants.columnKeys().contains(new ColumnKey(
                            pageKey.systemId(), pageKey.menuId(), pageKey.pageId(), column.getColumnId())))
                    .toList());
        }
        Map<Long, List<Menu>> menusBySystem = systemMenus.stream().collect(Collectors.groupingBy(
                SystemMenu::getSystemId, LinkedHashMap::new,
                Collectors.mapping(item -> menus.get(item.getMenuId()),
                        Collectors.collectingAndThen(Collectors.toList(), list -> list.stream()
                                .distinct().sorted(MENU_ORDER).toList()))));
        Map<MenuKey, List<Page>> pagesByMenu = pageKeys.stream().collect(Collectors.groupingBy(
                key -> new MenuKey(key.systemId(), key.menuId()), LinkedHashMap::new,
                Collectors.mapping(key -> pages.get(key.pageId()),
                        Collectors.collectingAndThen(Collectors.toList(), list -> list.stream()
                                .distinct().sorted(PAGE_ORDER).toList()))));
        for (System systemEntity : systems) {
            PermissionResource.SystemResource system = new PermissionResource.SystemResource();
            system.setSystemId(systemEntity.getSystemId());
            system.setCode(systemEntity.getSystemCode());
            system.setName(systemEntity.getSystemName());
            system.setSystemType(systemEntity.getSystemType());
            system.setIcon(systemEntity.getIcon());
            system.setPath(systemEntity.getPath());
            system.setOrderNum(systemEntity.getOrderNum());
            List<Menu> menuEntities = menusBySystem.getOrDefault(systemEntity.getSystemId(), List.of());
            Map<Long, PermissionResource.MenuResource> menuResources = menuEntities.stream().collect(Collectors.toMap(
                    Menu::getMenuId, menuEntity -> {
                        PermissionResource.MenuResource resource = new PermissionResource.MenuResource();
                        resource.setMenuId(menuEntity.getMenuId());
                        resource.setName(menuEntity.getMenuName());
                        resource.setParentId(menuEntity.getParentId());
                        resource.setOrderNum(menuEntity.getOrderNum());
                        resource.setPath(menuEntity.getPath());
                        resource.setIcon(menuEntity.getIcon());
                        return resource;
                    }, (left, right) -> left, LinkedHashMap::new));
            List<PermissionResource.MenuResource> menuRoots = new ArrayList<>();
            for (Menu menuEntity : menuEntities) {
                PermissionResource.MenuResource menuResource = menuResources.get(menuEntity.getMenuId());
                List<Page> pageEntities = pagesByMenu.getOrDefault(
                        new MenuKey(systemEntity.getSystemId(), menuEntity.getMenuId()), List.of());
                Map<Long, PermissionResource.PageResource> pageResources = pageEntities.stream().collect(Collectors.toMap(
                        Page::getPageId, pageEntity -> {
                            PermissionResource.PageResource resource = new PermissionResource.PageResource();
                            resource.setPageId(pageEntity.getPageId());
                            resource.setName(pageEntity.getPageName());
                            resource.setParentId(pageEntity.getParentId());
                            resource.setOrderNum(pageEntity.getOrderNum());
                            resource.setPath(pageEntity.getPath());
                            resource.setComponent(pageEntity.getComponent());
                            resource.setRouteName(pageEntity.getRouteName());
                            resource.setIcon(pageEntity.getIcon());
                            return resource;
                        }, (left, right) -> left, LinkedHashMap::new));
                List<PermissionResource.PageResource> pageRoots = new ArrayList<>();
                for (Page pageEntity : pageEntities) {
                    PermissionResource.PageResource pageResource = pageResources.get(pageEntity.getPageId());
                    PageKey key = new PageKey(systemEntity.getSystemId(), menuEntity.getMenuId(), pageEntity.getPageId());
                    pageResource.setColumnPermissionConfigured(!definedColumns.getOrDefault(pageEntity.getPageId(), List.of()).isEmpty());
                    buttons.getOrDefault(key, List.of()).stream().map(buttonEntity -> {
                        PermissionResource.BtnResource resource = new PermissionResource.BtnResource();
                        resource.setBtnId(buttonEntity.getBtnId());
                        resource.setName(buttonEntity.getBtnName());
                        resource.setOrderNum(buttonEntity.getOrderNum());
                        return resource;
                    }).forEach(pageResource.getBtns()::add);
                    columns.getOrDefault(key, List.of()).stream().map(columnEntity -> {
                        PermissionResource.ColumnResource resource = new PermissionResource.ColumnResource();
                        resource.setColumnId(columnEntity.getColumnId());
                        resource.setParentId(columnEntity.getParentId());
                        resource.setCode(columnEntity.getColumnCode());
                        resource.setName(columnEntity.getColumnName());
                        resource.setDataType(columnEntity.getDataType());
                        resource.setDataSource(columnEntity.getDataSource());
                        resource.setDataSourceParams(columnEntity.getDataSourceParams());
                        resource.setOrderNum(columnEntity.getOrderNum());
                        return resource;
                    }).forEach(pageResource.getColumns()::add);
                    PermissionResource.PageResource parentPage = pageResources.get(pageEntity.getParentId());
                    if (parentPage == null) {
                        pageRoots.add(pageResource);
                    } else {
                        parentPage.getChildren().add(pageResource);
                    }
                }
                menuResource.getPages().addAll(pageRoots);
                PermissionResource.MenuResource parentMenu = menuResources.get(menuEntity.getParentId());
                if (parentMenu == null) {
                    menuRoots.add(menuResource);
                } else {
                    parentMenu.getChildren().add(menuResource);
                }
            }
            system.getMenus().addAll(menuRoots);
            result.getSystems().add(system);
        }
        return result;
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
