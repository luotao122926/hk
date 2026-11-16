package com.hk.common.core.constant;

/**
 * 跨服务请求头常量。
 *
 * @author hk
 * @date 2026-07-30 16:10:00
 */
public final class RequestHeaderConstants {

    /**
     * 跨服务链路编号请求头和响应头。
     */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /**
     * 业务系统编码请求头。
     */
    public static final String SYSTEM_HEADER = "system";

    /**
     * 当前业务租户标识请求头。
     */
    public static final String TENANT_HEADER = "tenant";

    /**
     * 当前权限系统标识请求头。
     */
    public static final String PERMISSION_SYSTEM_HEADER = "X-System-Id";

    /**
     * 当前权限菜单标识请求头。
     */
    public static final String PERMISSION_MENU_HEADER = "X-Menu-Id";

    /**
     * 当前权限页面标识请求头。
     */
    public static final String PERMISSION_PAGE_HEADER = "X-Page-Id";

    /**
     * 禁止创建跨服务请求头常量实例。
     */
    private RequestHeaderConstants() {
    }
}
