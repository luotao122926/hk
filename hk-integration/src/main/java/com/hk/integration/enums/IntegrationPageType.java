package com.hk.integration.enums;

/**
 * 主动访问第三方接口的分页类型。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public enum IntegrationPageType {
    /**
     * 不分页。
     */
    NONE,

    /**
     * 页码分页。
     */
    PAGE,

    /**
     * 游标分页。
     */
    CURSOR,

    /**
     * 时间区间增量分页。
     */
    TIME
}
