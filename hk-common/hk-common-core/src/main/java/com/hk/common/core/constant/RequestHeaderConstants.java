package com.hk.common.core.constant;

/**
 * 跨服务请求头常量。
 *
 * @author hk
 * @date 2026-07-30 16:10:00
 */
public final class RequestHeaderConstants {

    /**
     * 业务系统编码请求头。
     */
    public static final String SYSTEM_HEADER = "system";

    /**
     * 当前业务租户标识请求头。
     */
    public static final String TENANT_HEADER = "tenant";

    /**
     * 禁止创建跨服务请求头常量实例。
     */
    private RequestHeaderConstants() {
    }
}
