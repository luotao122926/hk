package com.hk.system.service.impl;

import com.hk.system.domain.Menu;
import com.hk.system.mapper.MenuMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证路由按字段组合校验，并兼容移动菜单时的根路由约束。
 *
 * @author hk
 * @date 2026-10-27 11:30:00
 */
class MenuRouteUniquenessTest {

    /**
     * 新增路由不能与同级记录重复。
     */
    @Test
    void rejectsExistingRouteWithoutCheckingMenuId() {
        MenuMapper mapper = mock(MenuMapper.class);
        MenuServiceImpl service = new MenuServiceImpl();
        ReflectionTestUtils.setField(service, "menuMapper", mapper);
        Menu existing = route(10L);
        when(mapper.selectMenusByPath("items")).thenReturn(List.of(existing));

        assertFalse(service.checkRoutePathUnique("items", 10L));
        assertTrue(service.checkRoutePathUnique("items", 20L));
        assertFalse(service.checkRoutePathUnique("items", 0L));
    }

    /**
     * 移至根节点时按原路由组合跳过原记录，其他记录仍能触发冲突。
     */
    @Test
    void checksMovedRouteUsingOriginalFieldValues() {
        MenuMapper mapper = mock(MenuMapper.class);
        MenuServiceImpl service = new MenuServiceImpl();
        ReflectionTestUtils.setField(service, "menuMapper", mapper);
        when(mapper.selectMenusByPath("items"))
                .thenReturn(List.of(route(10L)), List.of(route(10L), route(20L)));

        assertTrue(service.checkRoutePathUnique("items", 0L, "items", 10L));
        assertFalse(service.checkRoutePathUnique("items", 0L, "items", 10L));
    }

    /**
     * 创建不含菜单主键的路由记录。
     *
     * @param parentId 父菜单标识
     * @return 路由记录
     */
    private Menu route(Long parentId) {
        Menu menu = new Menu();
        menu.setPath("items");
        menu.setParentId(parentId);
        return menu;
    }
}
