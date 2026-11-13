package com.hk.system.user.controller;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.common.security.auth.service.TokenService;
import com.hk.system.api.model.LoginUser;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.configuration.service.IConfigService;
import com.hk.system.permission.controller.PermissionResourceController;
import com.hk.system.permission.service.IPermissionService;
import com.hk.system.tenant.service.ITenantService;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.user.domain.User;
import com.hk.system.user.service.IUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证普通用户信息查询复用权限快照，显式刷新入口仍重新加载权限。
 *
 * @author hk
 * @date 2026-11-04 16:20:00
 */
class UserPermissionSnapshotTest {

    /**
     * 清理每个用例的登录上下文，避免线程复用污染后续测试。
     */
    @AfterEach
    void clearLoginContext() {
        SecurityContextHolder.remove();
    }

    /**
     * 完整快照无需重算，缺失、旧格式或其他用户的快照仅在首次访问时补载。
     *
     * @param state 登录快照状态
     */
    @ParameterizedTest
    @ValueSource(strings = {"complete", "configurationError", "resources", "roles", "data", "format", "user"})
    void reusesSnapshotsAndLoadsIncompleteOnesOnce(String state) {
        LoginUser login = login();
        switch (state) {
            case "configurationError" -> login.getDataPermission().setConfigurationError("自定义规则配置错误");
            case "resources" -> login.setPermissionResource(null);
            case "roles" -> login.setRoles(null);
            case "data" -> login.setDataPermission(null);
            case "format" -> login.getDataPermission().setFormatVersion(1);
            case "user" -> login.getDataPermission().setUserId(99L);
            default -> {
            }
        }
        IUserService users = mock(IUserService.class);
        UserConvert convert = mock(UserConvert.class);
        IPermissionService permissions = mock(IPermissionService.class);
        User databaseUser = new User();
        databaseUser.setId(2L);
        when(users.getById(2L)).thenReturn(databaseUser);
        when(convert.toVo(databaseUser)).thenReturn(login.getSysUser());
        doAnswer(invocation -> {
            login.setRoles(Set.of());
            login.setPermissionResource(new PermissionResource());
            DataScopePermission data = new DataScopePermission();
            data.setUserId(2L);
            data.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
            login.setDataPermission(data);
            return null;
        }).when(permissions).loadPermissions(login);
        UserController controller = new UserController();
        ReflectionTestUtils.setField(controller, "userService", users);
        ReflectionTestUtils.setField(controller, "userConvert", convert);
        ReflectionTestUtils.setField(controller, "permissionService", permissions);
        ReflectionTestUtils.setField(controller, "tenantService", mock(ITenantService.class));
        ReflectionTestUtils.setField(controller, "tokenService", mock(TokenService.class));
        ReflectionTestUtils.setField(controller, "configService", mock(IConfigService.class));
        controller.getInfo();
        PermissionResource resource = login.getPermissionResource();
        DataScopePermission data = login.getDataPermission();
        controller.getInfo();
        assertSame(resource, login.getPermissionResource());
        assertSame(data, login.getDataPermission());
        int expectedLoads = Set.of("complete", "configurationError").contains(state) ? 0 : 1;
        verify(permissions, times(expectedLoads)).loadPermissions(login);
    }

    /**
     * 显式资源刷新每次都重新加载，并更新登录缓存。
     */
    @Test
    void explicitResourceRefreshStillReloadsPermissions() {
        LoginUser login = login();
        IUserService users = mock(IUserService.class);
        UserConvert convert = mock(UserConvert.class);
        IPermissionService permissions = mock(IPermissionService.class);
        TokenService tokens = mock(TokenService.class);
        User user = new User();
        user.setId(2L);
        when(users.getById(2L)).thenReturn(user);
        when(convert.toVo(user)).thenReturn(login.getSysUser());
        PermissionResourceController controller = new PermissionResourceController();
        ReflectionTestUtils.setField(controller, "userService", users);
        ReflectionTestUtils.setField(controller, "userConvert", convert);
        ReflectionTestUtils.setField(controller, "permissionService", permissions);
        ReflectionTestUtils.setField(controller, "tokenService", tokens);
        controller.resource();
        controller.resource();
        verify(permissions, times(2)).loadPermissions(login);
        verify(tokens, times(2)).setLoginUser(login);
    }

    /**
     * 创建空资源但结构完整的登录快照，空授权同样可以复用。
     *
     * @return 已绑定到当前线程的登录用户
     */
    private LoginUser login() {
        LoginUser login = new LoginUser();
        UserVO user = new UserVO();
        user.setId(2L);
        login.setUserid(2L);
        login.setSysUser(user);
        login.setRoles(Set.of());
        login.setPermissionResource(new PermissionResource());
        DataScopePermission data = new DataScopePermission();
        data.setUserId(2L);
        data.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        login.setDataPermission(data);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, login);
        SecurityContextHolder.setUserId("2");
        return login;
    }
}
