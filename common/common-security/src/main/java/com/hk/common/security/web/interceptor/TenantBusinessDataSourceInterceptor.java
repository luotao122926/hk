package com.hk.common.security.web.interceptor;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.hk.common.core.constant.RequestHeaderConstants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.tenant.model.TenantDataSourceConfig;
import com.hk.common.datasource.tenant.service.TenantRuntimeDataSourceManager;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.common.security.auth.model.LoginIdentity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.web.servlet.AsyncHandlerInterceptor;

import java.util.Map;

/**
 * 租户业务请求的数据源路由拦截器。
 *
 * @author hk
 * @date 2026-08-13 00:00:00
 */
public class TenantBusinessDataSourceInterceptor implements AsyncHandlerInterceptor {

    /**
     * 租户运行时数据源管理器。
     */
    private final TenantRuntimeDataSourceManager dataSourceManager;

    /**
     * 创建租户业务数据源路由拦截器。
     *
     * @param dataSourceManager 租户运行时数据源管理器
     */
    public TenantBusinessDataSourceInterceptor(TenantRuntimeDataSourceManager dataSourceManager) {
        this.dataSourceManager = dataSourceManager;
    }

    /**
     * 在业务事务开启前完成租户数据源切换。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param handler  当前处理器
     * @return 继续处理时返回 true
     */
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        String tenantHeader = request.getHeader(RequestHeaderConstants.TENANT_HEADER);
        Long tenantId = parseTenantIdOrNull(tenantHeader);
        if (tenantId == null) {
            return true;
        }
        LoginIdentity loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getTenantDataSourceKeys() == null) {
            return true;
        }
        String dataSourceKey = resolveDataSourceKey(loginUser, tenantHeader);
        if (dataSourceKey == null || dataSourceKey.isBlank()) {
            return true;
        }
        loginUser = requireLoginUser(loginUser);
        TenantDataSourceConfig config = dataSourceManager.findDataSource(dataSourceKey);
        if (config == null) {
            throw new ServiceException("租户数据源未加载或已停用");
        }
        checkTenantAccess(loginUser, tenantId);
        DynamicDataSourceContextHolder.push(config.getDataSourceKey());
        return true;
    }

    /**
     * 请求完成后清理动态数据源和租户权限上下文。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param handler  当前处理器
     * @param ex       请求异常
     */
    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, Exception ex) {
        clearContext();
    }

    /**
     * 请求进入异步处理后清理原始线程上下文。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param handler  当前处理器
     */
    @Override
    public void afterConcurrentHandlingStarted(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        clearContext();
    }

    /**
     * 校验当前登录用户的租户访问权限。
     *
     * @param loginUser 登录用户
     * @param tenantId  目标租户标识
     */
    private void checkTenantAccess(LoginIdentity loginUser, Long tenantId) {
        if (!UserConstants.isAdmin(loginUser.getUserid())
                && !UserConstants.SYSTEM_PLATFORM_USER.equals(loginUser.getSysUser().getUserType())
                && !containsTenant(loginUser.getTenantDataSourceKeys(), tenantId)) {
            throw new ServiceException("当前用户没有目标租户的访问权限");
        }
    }

    /**
     * 获取当前登录用户。
     *
     * @return 登录用户
     */
    private LoginIdentity requireLoginUser(LoginIdentity loginUser) {
        if (loginUser == null || loginUser.getSysUser() == null) {
            throw new ServiceException("租户业务请求缺少登录用户上下文");
        }
        return loginUser;
    }

    /**
     * 根据登录态租户信息解析数据源键。
     *
     * @param loginUser    登录用户
     * @param tenantHeader 目标租户请求头
     * @return 数据源键，未找到时返回空
     */
    private String resolveDataSourceKey(LoginIdentity loginUser, String tenantHeader) {
        Map<String, String> dataSourceKeys = loginUser.getTenantDataSourceKeys();
        return dataSourceKeys == null ? null : dataSourceKeys.get(tenantHeader);
    }

    /**
     * 判断租户是否存在于登录态租户数据源映射中。
     *
     * @param tenantDataSourceKeys 授权租户标识字符串与数据源键映射
     * @param tenantId             目标租户标识
     * @return 存在时返回 true
     */
    private boolean containsTenant(Map<String, String> tenantDataSourceKeys, Long tenantId) {
        return tenantId != null && tenantDataSourceKeys != null
                && tenantDataSourceKeys.containsKey(String.valueOf(tenantId));
    }

    /**
     * 解析租户请求头。
     *
     * @param value 租户请求头值
     * @return 租户标识，无法解析时返回空
     */
    private Long parseTenantIdOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * 清理当前线程的租户数据源上下文。
     */
    private void clearContext() {
        DynamicDataSourceContextHolder.poll();
    }
}
