package com.hk.common.security.permission;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.exception.ServiceException;

import java.util.Map;

/**
 * 当前请求的数据权限启用标记上下文。
 *
 * @author hk
 * @date 2026-10-14 13:30:00
 */
public final class DataPermissionContext {

    /**
     * 当前线程的数据权限启用深度。
     */
    private static final ThreadLocal<Integer> DEPTH = new ThreadLocal<>();

    /**
     * 禁止实例化线程上下文工具。
     */
    private DataPermissionContext() {
    }

    /**
     * 启用当前接口的数据权限过滤。
     */
    public static void push() {
        Integer depth = DEPTH.get();
        DEPTH.set(depth == null ? 1 : depth + 1);
    }

    /**
     * 退出当前启用范围，嵌套调用结束后仍保留外层启用状态。
     */
    public static void pop() {
        Integer depth = DEPTH.get();
        if (depth == null) {
            return;
        }
        if (depth <= 1) {
            DEPTH.remove();
        } else {
            DEPTH.set(depth - 1);
        }
    }

    /**
     * 从当前请求上下文取得已授权页面，系统、菜单和页面必须完整匹配登录权限。
     *
     * @return 页面标识，未指定页面时返回空
     * @throws ServiceException 请求指定的页面不在登录权限中时抛出
     */
    public static Long getPageId() {
        String scopeKey = SecurityContextHolder.get(SecurityConstants.REQUEST_PERMISSION_SCOPE);
        if (scopeKey.isBlank()) {
            return null;
        }
        Map<?, ?> scopes = SecurityContextHolder.get(SecurityConstants.COLUMN_PERMISSION_SCOPES, Map.class);
        if (scopes == null || !scopes.containsKey(scopeKey)) {
            throw new ServiceException("当前请求没有对应的系统、菜单、页面权限");
        }
        String[] scopeIds = scopeKey.split(":");
        try {
            if (scopeIds.length == 3) {
                long pageId = Long.parseLong(scopeIds[2]);
                if (pageId > 0) {
                    return pageId;
                }
            }
        } catch (NumberFormatException ex) {
            throw new ServiceException("页面权限上下文不合法");
        }
        throw new ServiceException("页面权限上下文不完整");
    }

    /**
     * 判断当前线程是否启用了数据权限。
     *
     * @return 当前接口已启用时返回 true
     */
    public static boolean isActive() {
        return DEPTH.get() != null;
    }
}
