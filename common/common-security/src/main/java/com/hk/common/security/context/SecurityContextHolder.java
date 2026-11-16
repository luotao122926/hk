package com.hk.common.security.context;

import com.hk.common.core.web.RequestContext;
import java.util.Map;

/**
 * 安全上下文门面，委托共享请求上下文，避免基础组件反向依赖安全实现。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
public final class SecurityContextHolder {

    /**
     * 禁止实例化安全上下文。
     */
    private SecurityContextHolder() {
    }

    /**
     * 写入安全属性。
     *
     * @param key 属性名称
     * @param value 属性值
     */
    public static void set(String key, Object value) {
        RequestContext.set(key, value);
    }

    /**
     * 读取字符串安全属性。
     *
     * @param key 属性名称
     * @return 属性值，缺失时为空字符串
     */
    public static String get(String key) {
        return RequestContext.get(key);
    }

    /**
     * 按明确类型读取安全属性。
     *
     * @param key 属性名称
     * @param type 目标类型
     * @param <T> 属性类型
     * @return 属性值，缺失时为空
     */
    public static <T> T get(String key, Class<T> type) {
        return RequestContext.get(key, type);
    }

    /**
     * 获取共享请求元数据映射。
     *
     * @return 当前线程的上下文映射
     */
    public static Map<String, Object> getLocalMap() {
        return RequestContext.getLocalMap();
    }

    /**
     * 安装或恢复共享请求元数据映射。
     *
     * @param map 请求元数据映射
     */
    public static void setLocalMap(Map<String, Object> map) {
        RequestContext.setLocalMap(map);
    }

    /**
     * 清理当前请求的全部安全属性。
     */
    public static void remove() {
        RequestContext.remove();
    }

    /**
     * 读取用户标识。
     *
     * @return 用户标识
     */
    public static Long getUserId() {
        return RequestContext.getUserId();
    }

    /**
     * 写入用户标识。
     *
     * @param value 用户标识
     */
    public static void setUserId(String value) {
        RequestContext.setUserId(value);
    }

    /**
     * 读取用户名称。
     *
     * @return 用户名称
     */
    public static String getUserName() {
        return RequestContext.getUserName();
    }

    /**
     * 写入用户名称。
     *
     * @param value 用户名称
     */
    public static void setUserName(String value) {
        RequestContext.setUserName(value);
    }

    /**
     * 读取会话标识。
     *
     * @return 会话标识
     */
    public static String getUserKey() {
        return RequestContext.getUserKey();
    }

    /**
     * 写入会话标识。
     *
     * @param value 会话标识
     */
    public static void setUserKey(String value) {
        RequestContext.setUserKey(value);
    }

    /**
     * 读取权限标识。
     *
     * @return 权限标识
     */
    public static String getPermission() {
        return RequestContext.getPermission();
    }

    /**
     * 写入权限标识。
     *
     * @param value 权限标识
     */
    public static void setPermission(String value) {
        RequestContext.setPermission(value);
    }
}
