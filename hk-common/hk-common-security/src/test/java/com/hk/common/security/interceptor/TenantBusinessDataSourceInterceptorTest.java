package com.hk.common.security.interceptor;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.hk.common.core.constant.RequestHeaderConstants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.model.TenantDataSourceConfig;
import com.hk.common.datasource.service.TenantRuntimeDataSourceManager;
import com.hk.system.api.domain.vo.SysUserVO;
import com.hk.system.api.model.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 请求头驱动的租户业务数据源路由测试。
 *
 * @author hk
 * @date 2026-08-13 00:00:00
 */
class TenantBusinessDataSourceInterceptorTest {

    /**
     * 测试结束后清理线程上下文。
     */
    @AfterEach
    void clearContext() {
        DynamicDataSourceContextHolder.clear();
        SecurityContextHolder.remove();
    }

    /**
     * 验证请求未携带租户时保持默认系统数据源。
     */
    @Test
    void shouldKeepPrimaryDataSourceWhenTenantHeaderIsMissing() {
        TenantRuntimeDataSourceManager manager = mock(TenantRuntimeDataSourceManager.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        boolean result = interceptor(manager).preHandle(request, mock(HttpServletResponse.class), new Object());

        assertTrue(result);
        assertNull(DynamicDataSourceContextHolder.peek());
        verify(manager, never()).findDataSource(org.mockito.ArgumentMatchers.any());
    }

    /**
     * 验证错误租户请求头不会影响默认系统数据源。
     */
    @Test
    void shouldKeepPrimaryDataSourceWhenTenantHeaderIsInvalid() {
        TenantRuntimeDataSourceManager manager = mock(TenantRuntimeDataSourceManager.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(RequestHeaderConstants.TENANT_HEADER)).thenReturn("invalid");

        interceptor(manager).preHandle(request, mock(HttpServletResponse.class), new Object());

        assertNull(DynamicDataSourceContextHolder.peek());
        verify(manager, never()).findDataSource(org.mockito.ArgumentMatchers.any());
    }

    /**
     * 验证租户映射未命中时保持默认系统数据源。
     */
    @Test
    void shouldKeepPrimaryDataSourceWhenTenantMappingIsMissing() {
        TenantRuntimeDataSourceManager manager = mock(TenantRuntimeDataSourceManager.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(RequestHeaderConstants.TENANT_HEADER)).thenReturn("8");
        setLoginUser("01", Map.of("1", "tenant:1"));

        interceptor(manager).preHandle(request, mock(HttpServletResponse.class), new Object());

        assertNull(DynamicDataSourceContextHolder.peek());
        verify(manager, never()).findDataSource(org.mockito.ArgumentMatchers.any());
    }

    /**
     * 验证请求携带授权租户时切换到对应业务数据源。
     */
    @Test
    void shouldSwitchDataSourceByTenantHeader() {
        setLoginUser("01", Map.of("7", "tenant:7"));
        TenantRuntimeDataSourceManager manager = mock(TenantRuntimeDataSourceManager.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(RequestHeaderConstants.TENANT_HEADER)).thenReturn("7");
        when(manager.findDataSource("tenant:7")).thenReturn(config("tenant:7"));

        interceptor(manager).preHandle(request, mock(HttpServletResponse.class), new Object());

        assertEquals("tenant:7", DynamicDataSourceContextHolder.peek());
    }

    /**
     * 验证租户已映射但数据源未加载时拒绝继续使用系统数据源。
     */
    @Test
    void shouldRejectWhenMappedTenantDataSourceIsMissing() {
        setLoginUser("01", Map.of("7", "tenant:7"));
        TenantRuntimeDataSourceManager manager = mock(TenantRuntimeDataSourceManager.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(RequestHeaderConstants.TENANT_HEADER)).thenReturn("7");
        when(manager.findDataSource("tenant:7")).thenReturn(null);

        ServiceException exception = assertThrows(ServiceException.class,
                () -> interceptor(manager).preHandle(request, mock(HttpServletResponse.class), new Object()));

        assertEquals("租户数据源未加载或已停用", exception.getMessage());
        assertNull(DynamicDataSourceContextHolder.peek());
    }

    /**
     * 验证系统平台账号不受角色租户列表约束。
     */
    @Test
    void shouldAllowSystemPlatformUserToAccessAnyLoadedTenant() {
        setLoginUser("00", Map.of("9", "tenant:9"));
        TenantRuntimeDataSourceManager manager = mock(TenantRuntimeDataSourceManager.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(RequestHeaderConstants.TENANT_HEADER)).thenReturn("9");
        when(manager.findDataSource("tenant:9")).thenReturn(config("tenant:9"));

        interceptor(manager).preHandle(request, mock(HttpServletResponse.class), new Object());

        assertEquals("tenant:9", DynamicDataSourceContextHolder.peek());
    }

    /**
     * 创建测试使用的租户数据源拦截器。
     *
     * @param manager 租户数据源管理器
     * @return 租户数据源拦截器
     */
    private TenantBusinessDataSourceInterceptor interceptor(TenantRuntimeDataSourceManager manager) {
        return new TenantBusinessDataSourceInterceptor(manager);
    }

    /**
     * 创建测试使用的租户数据源配置。
     *
     * @param dataSourceKey 数据源键
     * @return 租户数据源配置
     */
    private TenantDataSourceConfig config(String dataSourceKey) {
        TenantDataSourceConfig config = new TenantDataSourceConfig();
        config.setDataSourceKey(dataSourceKey);
        return config;
    }

    /**
     * 设置测试所需的 Redis 登录态上下文。
     *
     * @param userType 用户类型
     * @param tenantDataSourceKeys 授权租户标识字符串与数据源键映射
     */
    private void setLoginUser(String userType, Map<String, String> tenantDataSourceKeys) {
        SysUserVO user = new SysUserVO();
        user.setUserId(8L);
        user.setUserType(userType);
        LoginUser loginUser = new LoginUser();
        loginUser.setUserid(8L);
        loginUser.setSysUser(user);
        loginUser.setTenantDataSourceKeys(tenantDataSourceKeys);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, loginUser);
    }
}
