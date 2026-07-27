package com.hk.integration.enums;

/**
 * 第三方接口 Token 放置位置。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public enum IntegrationTokenPosition {
    /**
     * 请求头。
     */
    HEADER,

    /**
     * 查询参数。
     */
    QUERY,

    /**
     * 请求体。
     */
    BODY
}
