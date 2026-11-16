package com.hk.common.security.web.interceptor;

import com.hk.common.core.constant.RequestHeaderConstants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.core.exception.auth.NotLoginException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.web.annotation.ApiWhitelist;
import com.hk.common.security.auth.AuthUtil;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.common.security.auth.model.LoginIdentity;
import com.hk.common.security.permission.model.PermissionResource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.AsyncHandlerInterceptor;

import java.lang.annotation.Annotation;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 请求头登录认证与安全上下文拦截器。
 *
 * @author hk
 * @date 2026-07-30 13:00:00
 */
public class HeaderInterceptor implements AsyncHandlerInterceptor {

    /**
     * 校验当前接口的 Token 或白名单声明并建立安全上下文。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param handler  当前请求处理器
     * @return 校验通过时返回 true
     */
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        boolean optionalLogin = isFeignRequest(request) || isAnnotated(handlerMethod, ApiWhitelist.class);
        String token = SecurityUtils.getToken(request);
        if (StringUtils.isEmpty(token)) {
            if (optionalLogin) {
                return true;
            }
            throw new NotLoginException("No access token was provided");
        }
        LoginIdentity loginUser = AuthUtil.getLoginUser(token);
        if (StringUtils.isNull(loginUser)) {
            throw new NotLoginException("The access token is invalid or expired");
        }

        AuthUtil.verifyLoginUserExpire(loginUser);
        SecurityContextHolder.setUserId(String.valueOf(loginUser.getUserid()));
        SecurityContextHolder.setUserName(loginUser.getUsername());
        SecurityContextHolder.setUserKey(loginUser.getToken());
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, loginUser);
        PermissionResource permissionResource = loginUser.getPermissionResource() == null
                ? new PermissionResource() : loginUser.getPermissionResource();
        SecurityContextHolder.set(SecurityConstants.PERMISSION_RESOURCE, permissionResource);
        SecurityContextHolder.set(SecurityConstants.COLUMN_PERMISSION_SCOPES,
                buildColumnPermissionScopes(permissionResource));
        String systemId = request.getHeader(RequestHeaderConstants.PERMISSION_SYSTEM_HEADER);
        String menuId = request.getHeader(RequestHeaderConstants.PERMISSION_MENU_HEADER);
        String pageId = request.getHeader(RequestHeaderConstants.PERMISSION_PAGE_HEADER);
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE,
                systemId == null && menuId == null && pageId == null ? ""
                        : String.join(":", systemId == null ? "" : systemId,
                        menuId == null ? "" : menuId, pageId == null ? "" : pageId));
        return true;
    }

    /**
     * 根据当前登录用户的资源权限树构建页面列权限上下文。
     *
     * @param permissionResource 当前登录用户资源权限树
     * @return 系统、菜单、页面组合键与列编码集合映射
     */
    private Map<String, Set<String>> buildColumnPermissionScopes(PermissionResource permissionResource) {
        Map<String, Set<String>> scopes = new LinkedHashMap<>();
        if (permissionResource == null || permissionResource.getSystems() == null) {
            return scopes;
        }
        for (PermissionResource.SystemResource system : permissionResource.getSystems()) {
            if (system == null || system.getMenus() == null) {
                continue;
            }
            for (PermissionResource.MenuResource menu : system.getMenus()) {
                collectMenuColumnScopes(scopes, system.getSystemId(), menu);
            }
        }
        return scopes;
    }

    /**
     * 按实际菜单标识递归收集页面列权限。
     *
     * @param scopes   列权限范围
     * @param systemId 系统标识
     * @param menu     当前菜单
     */
    private void collectMenuColumnScopes(Map<String, Set<String>> scopes, Long systemId,
                                         PermissionResource.MenuResource menu) {
        if (menu == null) {
            return;
        }
        if (menu.getPages() != null) {
            for (PermissionResource.PageResource page : menu.getPages()) {
                collectPageColumnScopes(scopes, systemId, menu.getMenuId(), page);
            }
        }
        if (menu.getChildren() != null) {
            for (PermissionResource.MenuResource child : menu.getChildren()) {
                collectMenuColumnScopes(scopes, systemId, child);
            }
        }
    }

    /**
     * 按实际页面标识递归收集列权限。
     *
     * @param scopes   列权限范围
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @param page     当前页面
     */
    private void collectPageColumnScopes(Map<String, Set<String>> scopes, Long systemId,
                                         Long menuId, PermissionResource.PageResource page) {
        if (page == null) {
            return;
        }
        String scopeKey = systemId + ":" + menuId + ":" + page.getPageId();
        Set<String> columnCodes = scopes.computeIfAbsent(scopeKey, ignored -> new LinkedHashSet<>());
        if (page.getColumns() != null) {
            for (PermissionResource.ColumnResource column : page.getColumns()) {
                if (column != null && StringUtils.isNotEmpty(column.getCode())) {
                    columnCodes.add(column.getCode());
                }
            }
        }
        if (page.getChildren() != null) {
            for (PermissionResource.PageResource child : page.getChildren()) {
                collectPageColumnScopes(scopes, systemId, menuId, child);
            }
        }
    }

    /**
     * 判断当前请求是否由统一 Feign 拦截器发起。
     *
     * @param request HTTP 请求
     * @return 请求来源标识为内部 Feign 调用时返回 true
     */
    private boolean isFeignRequest(HttpServletRequest request) {
        return SecurityConstants.INNER.equals(request.getHeader(SecurityConstants.FROM_SOURCE));
    }

    /**
     * 判断处理方法或控制器类型是否标注指定注解。
     *
     * @param handler 请求处理方法
     * @param type    注解类型
     * @param <A>     注解泛型
     * @return 存在指定注解时返回 true
     */
    private <A extends Annotation> boolean isAnnotated(HandlerMethod handler, Class<A> type) {
        return handler.hasMethodAnnotation(type)
                || AnnotatedElementUtils.hasAnnotation(handler.getBeanType(), type);
    }

    /**
     * 请求完成后清理当前线程的安全上下文。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param handler  当前请求处理器
     * @param ex       请求处理异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        SecurityContextHolder.remove();
    }

    /**
     * 请求进入异步处理后清理原始 Servlet 线程的安全上下文。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param handler  当前请求处理器
     */
    @Override
    public void afterConcurrentHandlingStarted(HttpServletRequest request,
                                               HttpServletResponse response,
                                               Object handler) {
        SecurityContextHolder.remove();
    }
}
