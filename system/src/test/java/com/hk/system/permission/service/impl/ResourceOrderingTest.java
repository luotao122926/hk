package com.hk.system.permission.service.impl;

import com.hk.common.core.web.domain.BaseEntity;
import com.hk.system.permission.domain.vo.SystemResourceTreeNode;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.permission.mapper.RoleSystemMapper;
import com.hk.system.permission.mapper.RoleMenuMapper;
import com.hk.system.permission.mapper.RolePageMapper;
import com.hk.system.permission.mapper.RoleBtnMapper;
import com.hk.system.permission.mapper.RoleColumnMapper;
import com.hk.system.permission.service.IDataScopeService;
import com.hk.system.resource.domain.Btn;
import com.hk.system.resource.domain.Column;
import com.hk.system.resource.domain.Menu;
import com.hk.system.resource.domain.MenuPage;
import com.hk.system.resource.domain.Page;
import com.hk.system.resource.domain.System;
import com.hk.system.resource.domain.SystemMenu;
import com.hk.system.resource.domain.vo.TreeSelect;
import com.hk.system.resource.mapper.BtnMapper;
import com.hk.system.resource.mapper.ColumnMapper;
import com.hk.system.resource.mapper.MenuMapper;
import com.hk.system.resource.mapper.MenuPageMapper;
import com.hk.system.resource.mapper.PageMapper;
import com.hk.system.resource.mapper.SystemMapper;
import com.hk.system.resource.mapper.SystemMenuMapper;
import com.hk.system.resource.service.impl.MenuServiceImpl;
import com.hk.system.resource.service.impl.SystemServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.ReflectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 使用主键与序号顺序相反的数据验证用户资源和授权树的排序。
 *
 * @author hk
 * @date 2026-11-04 16:00:00
 */
class ResourceOrderingTest {

    /**
     * 菜单、页面根节点及子节点均按序号排列，按钮和列在各自类型内按序号排列。
     */
    @Test
    void sortsRoleResourcesAtEveryLevel() {
        RoleServiceImpl service = configuredService(RoleServiceImpl.class);
        var menus = service.selectRoleResourceTree(null).getResources().get(0).getChildren();
        assertEquals(List.of("system:1/menu:20", "system:1/menu:10", "system:1/menu:30"), ids(menus));
        var pages = menus.get(0).getChildren();
        assertEquals(List.of("system:1/menu:20/page:200", "system:1/menu:20/page:100", "system:1/menu:20/page:300"), ids(pages));
        assertEquals(List.of("system:1/menu:20/page:200/btn:2", "system:1/menu:20/page:200/btn:1",
                        "system:1/menu:20/page:200/btn:3", "system:1/menu:20/page:200/column:2",
                        "system:1/menu:20/page:200/column:1", "system:1/menu:20/page:200/column:3",
                        "system:1/menu:20/page:500", "system:1/menu:20/page:400"), ids(pages.get(0).getChildren()));
        assertEquals(List.of("system:1/menu:50", "system:1/menu:40"), ids(menus.get(1).getChildren().stream()
                .filter(node -> "MENU".equals(node.getMenuType())).toList()));
        assertEquals(List.of("system:1/menu:10/page:200", "system:1/menu:10/page:100", "system:1/menu:10/page:300"),
                ids(menus.get(1).getChildren().stream().filter(node -> "PAGE".equals(node.getMenuType())).toList()));
    }

    /**
     * 管理界面的菜单树、菜单下拉树及页面绑定树均不依赖数据库返回顺序。
     */
    @Test
    void sortsManagementTreesIncludingMissingParents() {
        SystemServiceImpl systems = configuredService(SystemServiceImpl.class);
        assertEquals(List.of("menu:20", "menu:10", "menu:30"),
                ids(systems.selectSystemResourceTree(null).getMenus()));
        MenuServiceImpl menus = configuredService(MenuServiceImpl.class);
        var pageTree = menus.selectMenuPageResourceTree(null).getMenus();
        assertEquals(List.of("page:200", "page:100", "page:300"), ids(pageTree));
        assertEquals(List.of("page:500", "page:400"), ids(pageTree.get(0).getChildren()));
        var tree = menus.buildMenuTreeSelect(menuRows());
        assertEquals(List.of(20L, 10L, 30L), tree.stream().map(TreeSelect::getId).toList());
        assertEquals(List.of(50L, 40L), tree.get(1).getChildren().stream().map(TreeSelect::getId).toList());
        assertEquals(List.of(20L, 10L, 30L), menus.buildMenuTree(menuRows()).stream().map(Menu::getId).toList());
    }

    /**
     * 构建共享的无序查询结果，故意使关联表顺序与业务序号相反。
     *
     * @param type 待验证的服务类型
     * @param <T> 服务类型
     * @return 已注入测试依赖的服务
     */
    private <T> T configuredService(Class<T> type) {
        SystemMapper systems = mock(SystemMapper.class);
        MenuMapper menus = mock(MenuMapper.class);
        PageMapper pages = mock(PageMapper.class);
        BtnMapper buttons = mock(BtnMapper.class);
        ColumnMapper columns = mock(ColumnMapper.class);
        SystemMenuMapper systemMenus = mock(SystemMenuMapper.class);
        MenuPageMapper menuPages = mock(MenuPageMapper.class);
        System system = resource(System.class, 1L, 1, 0L);
        system.setSystemType("0");
        List<Menu> menuRows = menuRows();
        List<Page> pageRows = List.of(resource(Page.class, 100L, 20, 0L), resource(Page.class, 200L, 10, 0L),
                resource(Page.class, 300L, null, 0L), resource(Page.class, 400L, 20, 200L),
                resource(Page.class, 500L, 10, 200L));
        List<Btn> buttonRows = List.of(resource(Btn.class, 1L, 20, 0L), resource(Btn.class, 2L, 10, 0L),
                resource(Btn.class, 3L, null, 0L));
        buttonRows.forEach(button -> button.setPageId(200L));
        List<Column> columnRows = List.of(resource(Column.class, 1L, 20, 0L), resource(Column.class, 2L, 10, 0L),
                resource(Column.class, 3L, null, 0L));
        columnRows.forEach(column -> column.setPageId(200L));
        List<SystemMenu> systemRelations = menuRows.stream().map(menu -> {
            SystemMenu relation = new SystemMenu();
            relation.setSystemId(1L);
            relation.setMenuId(menu.getId());
            return relation;
        }).toList();
        List<MenuPage> pageRelations = List.of(10L, 20L).stream().flatMap(menuId -> pageRows.stream().map(page -> {
            MenuPage relation = new MenuPage();
            relation.setMenuId(menuId);
            relation.setPageId(page.getId());
            return relation;
        })).toList();
        when(systems.selectSystemAll()).thenReturn(List.of(system));
        when(systems.selectList(any())).thenReturn(List.of(system));
        when(menus.selectMenuList(any())).thenReturn(menuRows);
        when(menus.selectByIds(anyCollection())).thenReturn(menuRows);
        when(pages.selectPageAll()).thenReturn(pageRows);
        when(pages.selectByIds(anyCollection())).thenReturn(pageRows);
        when(buttons.selectBtnAll()).thenReturn(buttonRows);
        when(buttons.selectList(any())).thenReturn(buttonRows.stream()
                .sorted(Comparator.comparing(Btn::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Btn::getId)).toList());
        when(columns.selectColumnAll()).thenReturn(columnRows);
        when(columns.selectList(any())).thenReturn(columnRows.stream()
                .sorted(Comparator.comparing(Column::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Column::getId)).toList());
        when(systemMenus.selectSystemMenuAll()).thenReturn(systemRelations);
        List<Long> orderedMenuIds = menuRows.stream()
                .sorted(Comparator.comparing(Menu::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Menu::getId)).map(Menu::getId).toList();
        when(systemMenus.selectBySystemIds(any())).thenReturn(systemRelations.stream()
                .sorted(Comparator.comparing(relation -> orderedMenuIds.indexOf(relation.getMenuId()))).toList());
        when(menuPages.selectMenuPageList(any())).thenReturn(pageRelations);
        List<Long> orderedPageIds = pageRows.stream()
                .sorted(Comparator.comparing(Page::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Page::getId)).map(Page::getId).toList();
        when(menuPages.selectByMenuIds(any())).thenReturn(pageRelations.stream()
                .sorted(Comparator.comparing(relation -> orderedPageIds.indexOf(relation.getPageId()))).toList());
        Map<String, Object> dependencies = Map.ofEntries(Map.entry("systemMapper", systems), Map.entry("menuMapper", menus),
                Map.entry("pageMapper", pages), Map.entry("btnMapper", buttons), Map.entry("columnMapper", columns),
                Map.entry("systemMenuMapper", systemMenus), Map.entry("menuPageMapper", menuPages),
                Map.entry("dataScopeService", mock(IDataScopeService.class)), Map.entry("roleMapper", mock(RoleMapper.class)),
                Map.entry("roleSystemMapper", mock(RoleSystemMapper.class)), Map.entry("roleMenuMapper", mock(RoleMenuMapper.class)),
                Map.entry("rolePageMapper", mock(RolePageMapper.class)), Map.entry("roleBtnMapper", mock(RoleBtnMapper.class)),
                Map.entry("roleColumnMapper", mock(RoleColumnMapper.class)));
        T service = BeanUtils.instantiateClass(type);
        dependencies.forEach((name, dependency) -> {
            if (ReflectionUtils.findField(type, name) != null) {
                ReflectionTestUtils.setField(service, name, dependency);
            }
        });
        return service;
    }

    /**
     * 构建根菜单及嵌套子菜单的无序输入。
     *
     * @return 待组装的菜单
     */
    private List<Menu> menuRows() {
        return List.of(resource(Menu.class, 10L, 20, 0L), resource(Menu.class, 20L, 10, 0L),
                resource(Menu.class, 30L, null, 0L), resource(Menu.class, 40L, 20, 10L),
                resource(Menu.class, 50L, 10, 10L));
    }

    /**
     * 创建带指定序号的资源，父节点字段仅对支持层级的资源设置。
     *
     * @param type 资源类型
     * @param id 资源主键
     * @param orderNum 业务序号
     * @param parentId 父节点主键
     * @param <T> 资源类型
     * @return 测试资源
     */
    private <T extends BaseEntity> T resource(Class<T> type, Long id, Integer orderNum, Long parentId) {
        T entity = BeanUtils.instantiateClass(type);
        entity.setId(id);
        entity.setStatus("0");
        BeanWrapperImpl wrapper = new BeanWrapperImpl(entity);
        wrapper.setPropertyValue("orderNum", orderNum);
        if (wrapper.isWritableProperty("parentId")) {
            wrapper.setPropertyValue("parentId", parentId);
        }
        return entity;
    }

    /**
     * 读取树节点标识，保留服务返回顺序。
     *
     * @param nodes 树节点
     * @return 节点标识列表
     */
    private List<String> ids(List<SystemResourceTreeNode> nodes) {
        return nodes.stream().map(SystemResourceTreeNode::getId).toList();
    }
}
