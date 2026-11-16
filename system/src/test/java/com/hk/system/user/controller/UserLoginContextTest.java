package com.hk.system.user.controller;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.model.LoginUser;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.permission.service.IPermissionService;
import com.hk.system.tenant.domain.Tenant;
import com.hk.system.tenant.service.ITenantService;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.user.domain.User;
import com.hk.system.user.service.IUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证基础认证账号查询与完整登录上下文加载的职责分离。
 *
 * @author hk
 * @date 2026-11-06 10:46:19
 */
class UserLoginContextTest {

    /**
     * 用户持久化服务。
     */
    private IUserService users;

    /**
     * 用户对象转换器。
     */
    private UserConvert convert;

    /**
     * 权限快照加载服务。
     */
    private IPermissionService permissions;

    /**
     * 租户上下文加载服务。
     */
    private ITenantService tenants;

    /**
     * 待验证的内部用户接口。
     */
    private UserController controller;

    /**
     * 当前数据库中的账号。
     */
    private User user;

    /**
     * 远程返回的账号模型。
     */
    private UserVO view;

    /**
     * 注入接口协作组件并准备有效账号。
     */
    @BeforeEach
    void setUp() {
        users = mock(IUserService.class);
        convert = mock(UserConvert.class);
        permissions = mock(IPermissionService.class);
        tenants = mock(ITenantService.class);
        controller = new UserController();
        ReflectionTestUtils.setField(controller, "userService", users);
        ReflectionTestUtils.setField(controller, "userConvert", convert);
        ReflectionTestUtils.setField(controller, "permissionService", permissions);
        ReflectionTestUtils.setField(controller, "tenantService", tenants);
        user = new User();
        user.setId(2L);
        user.setUserName("tester");
        user.setStatus("0");
        user.setDelFlag("0");
        view = new UserVO();
        view.setId(2L);
        view.setPassword("encoded-password");
        when(users.selectUserByUserName("tester")).thenReturn(user);
        when(convert.toVo(user)).thenReturn(view);
    }

    /**
     * 基础账号查询仅查询用户并转换，不触发任何权限和租户计算。
     */
    @Test
    void loadsOnlyBasicAccountBeforeAuthentication() {
        var result = controller.loginAccount("tester", SecurityConstants.INNER);
        assertSame(view, result.getData());
        assertEquals("encoded-password", result.getData().getPassword());
        verify(users).selectUserByUserName("tester");
        verifyNoInteractions(permissions, tenants);
    }

    /**
     * 无账号时返回失败，不触发下游计算。
     */
    @Test
    void rejectsMissingAccountWithoutDownstreamLoading() {
        when(users.selectUserByUserName("tester")).thenReturn(null);
        assertEquals(AjaxResult.FAIL, controller.loginAccount("tester", SecurityConstants.INNER).getCode());
        assertEquals(AjaxResult.FAIL, controller.info("tester", SecurityConstants.INNER).getCode());
        verifyNoInteractions(permissions, tenants, convert);
    }

    /**
     * 完整上下文接口负责加载权限及可访问租户，并直接返回给认证服务建立会话。
     */
    @Test
    void assemblesCompletePermissionsAndTenantContextAfterAuthentication() {
        Tenant tenant = new Tenant();
        tenant.setId(42L);
        tenant.setDataSourceKey("tenant-42");
        when(tenants.selectAccessibleTenants(2L)).thenReturn(List.of(tenant));
        doAnswer(invocation -> {
            LoginUser login = invocation.getArgument(0);
            login.setRoles(Set.of());
            login.setPermissionResource(new PermissionResource());
            DataScopePermission data = new DataScopePermission();
            data.setUserId(2L);
            data.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
            login.setDataPermission(data);
            return null;
        }).when(permissions).loadPermissions(any());
        var result = controller.info("tester", SecurityConstants.INNER);
        assertEquals(AjaxResult.SUCCESS, result.getCode());
        LoginUser context = result.getData();
        assertSame(view, context.getSysUser());
        assertNotNull(context.getRoles());
        assertNotNull(context.getPermissionResource());
        assertEquals(2L, context.getDataPermission().getUserId());
        assertEquals(42L, context.getDefaultTenantId());
        assertEquals(Map.of("42", "tenant-42"), context.getTenantDataSourceKeys());
        verify(permissions).loadPermissions(context);
        verify(tenants).selectAccessibleTenants(2L);
    }

    /**
     * 账号在认证后被停用或删除时，完整上下文接口不再加载其权限和租户。
     *
     * @param state 账号失效状态
     */
    @ParameterizedTest
    @ValueSource(strings = {"disabled", "deleted"})
    void rejectsUnavailableAccountsBeforeBuildingContext(String state) {
        if ("disabled".equals(state)) {
            user.setStatus("1");
        } else {
            user.setDelFlag("2");
        }
        assertEquals(AjaxResult.FAIL, controller.info("tester", SecurityConstants.INNER).getCode());
        verifyNoInteractions(permissions, tenants);
    }

    /**
     * 两类登录内部接口都拒绝普通外部来源，避免返回认证账号及密码摘要。
     *
     * @param state 请求来源形式
     */
    @ParameterizedTest
    @ValueSource(strings = {"missing", "external"})
    void rejectsNonInternalRequests(String state) {
        String source = "missing".equals(state) ? null : "external";
        assertEquals(AjaxResult.FAIL, controller.loginAccount("tester", source).getCode());
        assertEquals(AjaxResult.FAIL, controller.info("tester", source).getCode());
        verifyNoInteractions(users, convert, permissions, tenants);
    }
}
