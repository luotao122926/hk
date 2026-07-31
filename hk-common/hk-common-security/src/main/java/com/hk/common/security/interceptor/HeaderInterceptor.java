package com.hk.common.security.interceptor;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.exception.auth.NotLoginException;
import com.hk.common.core.utils.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.common.security.annotation.InnerAuth;
import com.hk.common.security.auth.AuthUtil;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import com.hk.system.api.model.PermissionResource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.AsyncHandlerInterceptor;

import java.lang.annotation.Annotation;

/**
 * 请求头登录认证与安全上下文拦截器。
 *
 * @author hk
 * @date 2026-07-30 13:00:00
 */
public class HeaderInterceptor implements AsyncHandlerInterceptor {

    /**
     * 校验当前接口的 token 或内部调用身份并建立安全上下文。
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @param handler 当前请求处理器
     * @return 校验通过时返回 true
     */
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        if (isAnnotated(handlerMethod, ApiWhitelist.class)) {
            return true;
        }
        if (isAnnotated(handlerMethod, InnerAuth.class)) {
            setForwardedContext(request);
            return true;
        }

        String token = SecurityUtils.getToken();
        if (StringUtils.isEmpty(token)) {
            throw new NotLoginException("No access token was provided");
        }
        LoginUser loginUser = AuthUtil.getLoginUser(token);
        if (StringUtils.isNull(loginUser)) {
            throw new NotLoginException("The access token is invalid or expired");
        }

        AuthUtil.verifyLoginUserExpire(loginUser);
        SecurityContextHolder.setUserId(String.valueOf(loginUser.getUserid()));
        SecurityContextHolder.setUserName(loginUser.getUsername());
        SecurityContextHolder.setUserKey(loginUser.getToken());
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, loginUser);
        SecurityContextHolder.set(SecurityConstants.PERMISSION_RESOURCE,
                loginUser.getPermissionResource() == null ? new PermissionResource() : loginUser.getPermissionResource());
        return true;
    }

    /**
     * 从内部调用请求头恢复转发的用户上下文。
     *
     * @param request HTTP 请求
     */
    private void setForwardedContext(HttpServletRequest request) {
        SecurityContextHolder.setUserId(ServletUtils.getHeader(request, SecurityConstants.DETAILS_USER_ID));
        SecurityContextHolder.setUserName(ServletUtils.getHeader(request, SecurityConstants.DETAILS_USERNAME));
        SecurityContextHolder.setUserKey(ServletUtils.getHeader(request, SecurityConstants.USER_KEY));
    }

    /**
     * 判断处理方法或控制器类型是否标注指定注解。
     *
     * @param handler 请求处理方法
     * @param type 注解类型
     * @param <A> 注解泛型
     * @return 存在指定注解时返回 true
     */
    private <A extends Annotation> boolean isAnnotated(HandlerMethod handler, Class<A> type) {
        return handler.hasMethodAnnotation(type) || handler.getBeanType().isAnnotationPresent(type);
    }

    /**
     * 请求完成后清理当前线程的安全上下文。
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @param handler 当前请求处理器
     * @param ex 请求处理异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        SecurityContextHolder.remove();
    }

    /**
     * 请求进入异步处理后清理原始 Servlet 线程的安全上下文。
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @param handler 当前请求处理器
     */
    @Override
    public void afterConcurrentHandlingStarted(HttpServletRequest request,
                                               HttpServletResponse response,
                                               Object handler) {
        SecurityContextHolder.remove();
    }
}
