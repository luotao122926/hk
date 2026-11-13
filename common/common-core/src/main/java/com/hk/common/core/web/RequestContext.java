package com.hk.common.core.web;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.utils.text.Convert;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 共享请求元数据存储，供基础设施和上层安全组件使用同一份线程上下文。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
public final class RequestContext {

    /**
     * 当前请求的元数据，不依赖具体登录模型。
     */
    private static final TransmittableThreadLocal<Map<String, Object>> LOCAL = new TransmittableThreadLocal<>();

    /**
     * 禁止实例化请求上下文。
     */
    private RequestContext() {
    }

    /**
     * 写入请求属性，空值沿用空字符串约定。
     *
     * @param key 属性名称
     * @param value 属性值
     */
    public static void set(String key, Object value) {
        getLocalMap().put(key, value == null ? "" : value);
    }

    /**
     * 读取字符串属性，属性缺失时返回空字符串。
     *
     * @param key 属性名称
     * @return 属性值
     */
    public static String get(String key) {
        return Convert.toStr(getLocalMap().getOrDefault(key, ""));
    }

    /**
     * 按明确类型读取请求属性。
     *
     * @param key 属性名称
     * @param type 目标类型
     * @param <T> 属性类型
     * @return 属性值，不存在时返回空
     */
    public static <T> T get(String key, Class<T> type) {
        return type.cast(getLocalMap().get(key));
    }

    /**
     * 获取当前请求的元数据映射，首次访问时创建。
     *
     * @return 当前线程元数据
     */
    public static Map<String, Object> getLocalMap() {
        Map<String, Object> map = LOCAL.get();
        if (map == null) {
            map = new ConcurrentHashMap<>();
            LOCAL.set(map);
        }
        return map;
    }

    /**
     * 安装请求元数据，异步任务必须在结束时恢复原映射。
     *
     * @param map 请求元数据
     */
    public static void setLocalMap(Map<String, Object> map) {
        LOCAL.set(map);
    }

    /**
     * 清理当前线程的请求元数据。
     */
    public static void remove() {
        LOCAL.remove();
    }

    /**
     * 读取操作人标识。
     *
     * @return 操作人标识
     */
    public static Long getUserId() {
        return Convert.toLong(get(SecurityConstants.DETAILS_USER_ID), null);
    }

    /**
     * 写入操作人标识。
     *
     * @param value 操作人标识
     */
    public static void setUserId(String value) {
        set(SecurityConstants.DETAILS_USER_ID, value);
    }

    /**
     * 读取操作人名称。
     *
     * @return 操作人名称
     */
    public static String getUserName() {
        return get(SecurityConstants.DETAILS_USERNAME);
    }

    /**
     * 写入操作人名称。
     *
     * @param value 操作人名称
     */
    public static void setUserName(String value) {
        set(SecurityConstants.DETAILS_USERNAME, value);
    }

    /**
     * 读取会话标识。
     *
     * @return 会话标识
     */
    public static String getUserKey() {
        return get(SecurityConstants.USER_KEY);
    }

    /**
     * 写入会话标识。
     *
     * @param value 会话标识
     */
    public static void setUserKey(String value) {
        set(SecurityConstants.USER_KEY, value);
    }

    /**
     * 读取权限标识。
     *
     * @return 权限标识
     */
    public static String getPermission() {
        return get(SecurityConstants.ROLE_PERMISSION);
    }

    /**
     * 写入权限标识。
     *
     * @param value 权限标识
     */
    public static void setPermission(String value) {
        set(SecurityConstants.ROLE_PERMISSION, value);
    }
}
