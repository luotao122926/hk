package com.hk.system.permission.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.api.model.LoginUser;
import com.hk.system.api.model.PermissionResource;
import com.hk.system.resource.domain.Btn;
import com.hk.system.resource.domain.Column;
import com.hk.system.resource.domain.Menu;
import com.hk.system.resource.domain.MenuPage;
import com.hk.system.resource.domain.Page;
import com.hk.system.permission.domain.Role;
import com.hk.system.permission.domain.RoleSystem;
import com.hk.system.resource.domain.SystemMenu;
import com.hk.system.resource.domain.System;
import com.hk.system.resource.mapper.BtnMapper;
import com.hk.system.resource.mapper.ColumnMapper;
import com.hk.system.resource.mapper.MenuMapper;
import com.hk.system.resource.mapper.MenuPageMapper;
import com.hk.system.resource.mapper.PageMapper;
import com.hk.system.permission.mapper.RoleBtnMapper;
import com.hk.system.permission.mapper.RoleColumnMapper;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.permission.mapper.RoleMenuMapper;
import com.hk.system.permission.mapper.RolePageMapper;
import com.hk.system.permission.mapper.RoleSystemMapper;
import com.hk.system.resource.mapper.SystemMapper;
import com.hk.system.resource.mapper.SystemMenuMapper;
import com.hk.system.permission.service.IDataScopeService;
import com.hk.system.permission.service.IPermissionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 统一加载角色标识、页面资源及数据权限，复用当前用户和角色查询，始终使用主库。
 *
 * @author hk
 * @date 2026-10-15 17:45:00
 */
@Service
@DS("")
public class PermissionServiceImpl implements IPermissionService {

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
            .thenComparing(System::getId);
    /**
     * 菜单排序规则。
     */
    private static final Comparator<Menu> MENU_ORDER = Comparator
            .comparing(Menu::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Menu::getId);
    /**
     * 页面排序规则。
     */
    private static final Comparator<Page> PAGE_ORDER = Comparator
            .comparing(Page::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Page::getId);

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

    @Resource
    private IDataScopeService dataScopeService;

    /**
     * 一次加载有效角色，并同步构建页面权限和数据权限；异常规则不阻断菜单资源返回。
     *
     * @param loginUser 已包含数据库最新用户信息的登录上下文
     * @throws ServiceException 用户信息缺失时抛出
     */
    @Override
    public void loadPermissions(LoginUser loginUser) {
        if (loginUser == null || loginUser.getSysUser() == null || loginUser.getSysUser().getId() == null) {
            throw new ServiceException("加载权限必须提供当前用户信息");
        }
        UserVO user = loginUser.getSysUser();
        boolean allAccess = UserConstants.isAdmin(user.getId());
        List<Role> roles = allAccess ? List.of() : roleMapper.selectRolePermissionByUserId(user.getId()).stream()
                .filter(role -> CommonStatus.ENABLED.getCode().equals(role.getStatus()))
                .filter(role -> UserConstants.NORMAL.equals(role.getDelFlag()))
                .toList();
        List<Long> roleIds = roles.stream().map(Role::getId).distinct().toList();
        Set<String> roleKeys = new LinkedHashSet<>();
        if (allAccess) {
            roleKeys.add(Constants.SUPER_ADMIN);
        } else {
            roles.stream().filter(role -> StringUtils.isNotNull(role.getRoleKey())).forEach(role -> {
                Arrays.stream(role.getRoleKey().split(",")).map(String::trim)
                        .filter(key -> !key.isEmpty()).forEach(roleKeys::add);
            });
        }
        loginUser.setRoles(roleKeys);
        loginUser.setDataPermission(dataScopeService.getDataScope(user, roleIds));
        ResourceGrants grants;
        if (allAccess || roleIds.isEmpty()) {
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
                .filter(item -> CommonStatus.ENABLED.getCode().equals(item.getStatus()))
                .filter(item -> systemType.equals(item.getSystemType())).sorted(SYSTEM_ORDER).toList();
        PermissionResource result = new PermissionResource();
        loginUser.setPermissionResource(result);
        if (systems.isEmpty()) {
            return;
        }

        List<SystemMenu> systemMenus = systemMenuMapper.selectBySystemIds(
                        systems.stream().map(System::getId).toList()).stream()
                .filter(item -> allAccess || grants.menuKeys().contains(new MenuKey(item.getSystemId(), item.getMenuId())))
                .toList();
        Set<Long> menuIds = systemMenus.stream().map(SystemMenu::getMenuId).collect(Collectors.toSet());
        Map<Long, Menu> menus = menuIds.isEmpty() ? Map.of() : menuMapper.selectByIds(menuIds).stream()
                .filter(item -> CommonStatus.ENABLED.getCode().equals(item.getStatus()))
                .collect(Collectors.toMap(Menu::getId, Function.identity()));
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
                .filter(item -> CommonStatus.ENABLED.getCode().equals(item.getStatus()))
                .collect(Collectors.toMap(Page::getId, Function.identity()));
        pageKeys.removeIf(key -> !pages.containsKey(key.pageId()));

        Set<Long> pageIds = pageKeys.stream().map(PageKey::pageId)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, List<Btn>> definedButtons = pageIds.isEmpty() ? Map.of()
                : btnMapper.selectList(new LambdaQueryWrapper<Btn>()
                        .in(Btn::getPageId, pageIds).eq(Btn::getStatus, UserConstants.NORMAL)).stream()
                .sorted(Comparator.comparing(Btn::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Btn::getId))
                .collect(Collectors.groupingBy(Btn::getPageId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<Column>> definedColumns = pageIds.isEmpty() ? Map.of()
                : columnMapper.selectList(new LambdaQueryWrapper<Column>()
                        .in(Column::getPageId, pageIds).eq(Column::getStatus, UserConstants.NORMAL)).stream()
                .sorted(Comparator.comparing(Column::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Column::getId))
                .collect(Collectors.groupingBy(Column::getPageId, LinkedHashMap::new, Collectors.toList()));
        Map<PageKey, List<Btn>> buttons = new LinkedHashMap<>();
        for (PageKey pageKey : pageKeys) {
            buttons.put(pageKey, definedButtons.getOrDefault(pageKey.pageId(), List.of()).stream()
                    .filter(btn -> allAccess || grants.buttonKeys().contains(new ButtonKey(
                            pageKey.systemId(), pageKey.menuId(), pageKey.pageId(), btn.getId())))
                    .toList());
        }
        Map<PageKey, List<Column>> columns = new LinkedHashMap<>();
        for (PageKey pageKey : pageKeys) {
            columns.put(pageKey, definedColumns.getOrDefault(pageKey.pageId(), List.of()).stream()
                    .filter(column -> allAccess || grants.columnKeys().contains(new ColumnKey(
                            pageKey.systemId(), pageKey.menuId(), pageKey.pageId(), column.getId())))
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
            system.setSystemId(systemEntity.getId());
            system.setCode(systemEntity.getSystemCode());
            system.setName(systemEntity.getSystemName());
            system.setSystemType(systemEntity.getSystemType());
            system.setIcon(systemEntity.getIcon());
            system.setPath(systemEntity.getPath());
            system.setOrderNum(systemEntity.getOrderNum());
            List<Menu> menuEntities = menusBySystem.getOrDefault(systemEntity.getId(), List.of());
            Map<Long, PermissionResource.MenuResource> menuResources = menuEntities.stream().collect(Collectors.toMap(
                    Menu::getId, menuEntity -> {
                        PermissionResource.MenuResource resource = new PermissionResource.MenuResource();
                        resource.setMenuId(menuEntity.getId());
                        resource.setName(menuEntity.getMenuName());
                        resource.setParentId(menuEntity.getParentId());
                        resource.setOrderNum(menuEntity.getOrderNum());
                        resource.setPath(menuEntity.getPath());
                        resource.setIcon(menuEntity.getIcon());
                        return resource;
                    }, (left, right) -> left, LinkedHashMap::new));
            List<PermissionResource.MenuResource> menuRoots = new ArrayList<>();
            for (Menu menuEntity : menuEntities) {
                PermissionResource.MenuResource menuResource = menuResources.get(menuEntity.getId());
                List<Page> pageEntities = pagesByMenu.getOrDefault(
                        new MenuKey(systemEntity.getId(), menuEntity.getId()), List.of());
                Map<Long, PermissionResource.PageResource> pageResources = pageEntities.stream().collect(Collectors.toMap(
                        Page::getId, pageEntity -> {
                            PermissionResource.PageResource resource = new PermissionResource.PageResource();
                            resource.setPageId(pageEntity.getId());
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
                    PermissionResource.PageResource pageResource = pageResources.get(pageEntity.getId());
                    PageKey key = new PageKey(systemEntity.getId(), menuEntity.getId(), pageEntity.getId());
                    pageResource.setColumnPermissionConfigured(!definedColumns.getOrDefault(pageEntity.getId(), List.of()).isEmpty());
                    buttons.getOrDefault(key, List.of()).stream().map(buttonEntity -> {
                        PermissionResource.BtnResource resource = new PermissionResource.BtnResource();
                        resource.setBtnId(buttonEntity.getId());
                        resource.setName(buttonEntity.getBtnName());
                        resource.setOrderNum(buttonEntity.getOrderNum());
                        return resource;
                    }).forEach(pageResource.getBtns()::add);
                    columns.getOrDefault(key, List.of()).stream().map(columnEntity -> {
                        PermissionResource.ColumnResource resource = new PermissionResource.ColumnResource();
                        resource.setColumnId(columnEntity.getId());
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
    }

    /**
     * 从已加载资源树收集页面列权限，不再查询数据库。
     *
     * @param resource 当前用户页面权限树
     * @return 系统、最终菜单、最终页面组成的权限键与列编码集合
     */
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
     * 递归收集菜单及子菜单下的列权限，使用最终菜单构建权限键。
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
     * 递归收集页面及子页面的列权限，使用最终页面构建权限键。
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
