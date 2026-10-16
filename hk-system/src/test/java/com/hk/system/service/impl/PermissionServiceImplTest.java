package com.hk.system.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.aop.DynamicDataSourceAnnotationAdvisor;
import com.baomidou.dynamic.datasource.aop.DynamicDataSourceAnnotationInterceptor;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.hk.common.core.constant.Constants;
import com.hk.common.core.enums.DeptDataScope;
import com.hk.common.core.model.DataScopePermission;
import com.hk.system.api.domain.vo.UserVO;
import com.hk.system.api.model.LoginUser;
import com.hk.system.convert.DataScopeConvert;
import com.hk.system.domain.DataScope;
import com.hk.system.domain.Menu;
import com.hk.system.domain.Role;
import com.hk.system.domain.RoleMenu;
import com.hk.system.domain.RoleSystem;
import com.hk.system.domain.System;
import com.hk.system.domain.SystemMenu;
import com.hk.system.mapper.DataScopeColumnMapper;
import com.hk.system.mapper.DataScopeMapper;
import com.hk.system.mapper.MenuMapper;
import com.hk.system.mapper.MenuPageMapper;
import com.hk.system.mapper.RoleBtnMapper;
import com.hk.system.mapper.RoleColumnMapper;
import com.hk.system.mapper.RoleMapper;
import com.hk.system.mapper.RoleMenuMapper;
import com.hk.system.mapper.RolePageMapper;
import com.hk.system.mapper.RoleSystemMapper;
import com.hk.system.mapper.SystemMapper;
import com.hk.system.mapper.SystemMenuMapper;
import com.hk.system.service.IDataScopeService;
import com.hk.system.service.IPermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 统一权限装配校验，覆盖共享查询、菜单隔离和租户路由恢复。
 *
 * @author hk
 * @date 2026-10-15 17:45:00
 */
class PermissionServiceImplTest {

    /**
     * 被测权限服务。
     */
    private PermissionServiceImpl service;

    /**
     * 共享角色查询。
     */
    private RoleMapper roleMapper;

    /**
     * 角色系统授权。
     */
    private RoleSystemMapper roleSystemMapper;

    /**
     * 系统资源查询。
     */
    private SystemMapper systemMapper;

    /**
     * 数据权限装配依赖。
     */
    private IDataScopeService dataScopeService;

    /**
     * 当前用户及已授权菜单测试数据。
     */
    private LoginUser loginUser;

    /**
     * 准备父子菜单及一次角色查询，避免依赖外部数据库。
     */
    @BeforeEach
    void setUp() {
        service = new PermissionServiceImpl();
        roleMapper = mock(RoleMapper.class);
        roleSystemMapper = mock(RoleSystemMapper.class);
        systemMapper = mock(SystemMapper.class);
        dataScopeService = mock(IDataScopeService.class);
        RoleMenuMapper roleMenuMapper = mock(RoleMenuMapper.class);
        SystemMenuMapper systemMenuMapper = mock(SystemMenuMapper.class);
        MenuMapper menuMapper = mock(MenuMapper.class);
        ReflectionTestUtils.setField(service, "roleMapper", roleMapper);
        ReflectionTestUtils.setField(service, "roleSystemMapper", roleSystemMapper);
        ReflectionTestUtils.setField(service, "systemMapper", systemMapper);
        ReflectionTestUtils.setField(service, "dataScopeService", dataScopeService);
        ReflectionTestUtils.setField(service, "roleMenuMapper", roleMenuMapper);
        ReflectionTestUtils.setField(service, "rolePageMapper", mock(RolePageMapper.class));
        ReflectionTestUtils.setField(service, "roleBtnMapper", mock(RoleBtnMapper.class));
        ReflectionTestUtils.setField(service, "roleColumnMapper", mock(RoleColumnMapper.class));
        ReflectionTestUtils.setField(service, "systemMenuMapper", systemMenuMapper);
        ReflectionTestUtils.setField(service, "menuMapper", menuMapper);

        UserVO user = new UserVO();
        user.setUserId(101L);
        user.setUserName("hk");
        user.setUserType("01");
        loginUser = new LoginUser();
        loginUser.setSysUser(user);
        Role enabled = new Role(2L);
        enabled.setRoleKey("common, reader");
        enabled.setStatus("0");
        enabled.setDelFlag("0");
        Role disabled = new Role(3L);
        disabled.setRoleKey("disabled");
        disabled.setStatus("1");
        disabled.setDelFlag("0");
        when(roleMapper.selectRolePermissionByUserId(101L)).thenReturn(List.of(enabled, disabled));
        when(dataScopeService.getDataScope(user, List.of(2L))).thenReturn(new DataScopePermission());
        RoleSystem systemGrant = new RoleSystem();
        systemGrant.setSystemId(100L);
        when(roleSystemMapper.selectByRoleIds(List.of(2L))).thenReturn(List.of(systemGrant));
        System system = new System();
        system.setSystemId(100L);
        system.setSystemName("业务平台");
        system.setSystemType("1");
        system.setStatus("0");
        when(systemMapper.selectByIds(any())).thenReturn(List.of(system));

        Menu parent = new Menu();
        parent.setMenuId(200L);
        parent.setMenuName("基础数据");
        parent.setParentId(0L);
        parent.setStatus("0");
        Menu child = new Menu();
        child.setMenuId(201L);
        child.setMenuName("物料管理");
        child.setParentId(200L);
        child.setStatus("0");
        when(menuMapper.selectByIds(any())).thenReturn(List.of(parent, child));
        SystemMenu parentRelation = new SystemMenu();
        parentRelation.setSystemId(100L);
        parentRelation.setMenuId(200L);
        SystemMenu childRelation = new SystemMenu();
        childRelation.setSystemId(100L);
        childRelation.setMenuId(201L);
        when(systemMenuMapper.selectBySystemIds(List.of(100L))).thenReturn(List.of(parentRelation, childRelation));
        RoleMenu parentGrant = new RoleMenu();
        parentGrant.setSystemId(100L);
        parentGrant.setMenuId(200L);
        RoleMenu childGrant = new RoleMenu();
        childGrant.setSystemId(100L);
        childGrant.setMenuId(201L);
        when(roleMenuMapper.selectByRoleIds(List.of(2L))).thenReturn(List.of(parentGrant, childGrant));
        ReflectionTestUtils.setField(service, "menuPageMapper", mock(MenuPageMapper.class));
    }

    /**
     * 角色标识、页面树和数据权限共用一次有效角色查询，保留子菜单层级。
     */
    @Test
    void sharesRolesAcrossResourceAndDataPermissions() {
        service.loadPermissions(loginUser);

        assertEquals(Set.of("common", "reader"), loginUser.getRoles());
        var menus = loginUser.getPermissionResource().getSystems().get(0).getMenus();
        assertEquals(1, menus.size());
        assertEquals(200L, menus.get(0).getMenuId());
        assertEquals(201L, menus.get(0).getChildren().get(0).getMenuId());
        assertNotNull(loginUser.getDataPermission());
        verify(roleMapper).selectRolePermissionByUserId(101L);
        verify(dataScopeService).getDataScope(loginUser.getSysUser(), List.of(2L));
    }

    /**
     * 真实数据规则装配遇到空自定义部门时，用户仍能获取完整菜单资源。
     */
    @Test
    void preservesMenusWhenConfiguredDataScopeIsInvalid() {
        DataScopeServiceImpl rules = new DataScopeServiceImpl();
        DataScopeMapper mapper = mock(DataScopeMapper.class);
        DataScopeConvert convert = mock(DataScopeConvert.class);
        DataScope invalid = new DataScope();
        invalid.setId(2L);
        invalid.setRoleId(2L);
        invalid.setDataScope(DeptDataScope.CUSTOM.getCode());
        invalid.setDeptIds("[]");
        when(mapper.selectList(any())).thenReturn(List.of(invalid));
        when(convert.jsonToLongList("[]")).thenReturn(List.of());
        ReflectionTestUtils.setField(rules, "baseMapper", mapper);
        ReflectionTestUtils.setField(rules, "columnScopeMapper", mock(DataScopeColumnMapper.class));
        ReflectionTestUtils.setField(rules, "scopeConvert", convert);
        ReflectionTestUtils.setField(service, "dataScopeService", rules);

        service.loadPermissions(loginUser);

        assertEquals("自定义数据权限未配置部门，请重新配置规则", loginUser.getDataPermission().getConfigurationError());
        assertEquals(201L, loginUser.getPermissionResource().getSystems().get(0)
                .getMenus().get(0).getChildren().get(0).getMenuId());
    }

    /**
     * 无角色用户不执行空集合资源查询，数据范围由未配置规则语义处理。
     */
    @Test
    void skipsGrantQueriesWithoutRoles() {
        when(roleMapper.selectRolePermissionByUserId(101L)).thenReturn(List.of());

        service.loadPermissions(loginUser);

        assertEquals(Set.of(), loginUser.getRoles());
        assertEquals(List.of(), loginUser.getPermissionResource().getSystems());
        verifyNoInteractions(roleSystemMapper, systemMapper);
        verify(dataScopeService).getDataScope(loginUser.getSysUser(), List.of());
    }

    /**
     * 管理员沿用全部授权语义，不重复查询角色关联。
     */
    @Test
    void keepsAdministratorAccessWithoutRoleQueries() {
        loginUser.getSysUser().setUserId(1L);

        service.loadPermissions(loginUser);

        assertEquals(Set.of(Constants.SUPER_ADMIN), loginUser.getRoles());
        verifyNoInteractions(roleMapper, roleSystemMapper);
        verify(systemMapper).selectSystemAll();
    }

    /**
     * 租户请求加载权限始终访问主库，正常及异常返回后均恢复原租户。
     */
    @Test
    void loadsPermissionsOnPrimaryAndRestoresTenantAfterFailure() {
        when(roleMapper.selectRolePermissionByUserId(101L)).thenAnswer(invocation -> {
            assertEquals("", DynamicDataSourceContextHolder.peek());
            return List.of();
        });
        ProxyFactory factory = new ProxyFactory(service);
        factory.addAdvisor(new DynamicDataSourceAnnotationAdvisor(
                new DynamicDataSourceAnnotationInterceptor(true, null), DS.class));
        IPermissionService proxy = (IPermissionService) factory.getProxy();
        DynamicDataSourceContextHolder.push("tenant:7");
        try {
            proxy.loadPermissions(loginUser);
            assertEquals("tenant:7", DynamicDataSourceContextHolder.peek());
            doThrow(new IllegalStateException("权限读取失败")).when(roleMapper).selectRolePermissionByUserId(101L);
            assertThrows(IllegalStateException.class, () -> proxy.loadPermissions(loginUser));
            assertEquals("tenant:7", DynamicDataSourceContextHolder.peek());
        } finally {
            DynamicDataSourceContextHolder.clear();
        }
    }
}
