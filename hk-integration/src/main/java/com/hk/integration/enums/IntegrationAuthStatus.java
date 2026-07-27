package com.hk.integration.enums;

/**
 * 第三方接口鉴权状态。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public enum IntegrationAuthStatus {
    /**
     * 鉴权成功。
     */
    SUCCESS,

    /**
     * 鉴权失败。
     */
    FAIL,

    /**
     * 跳过鉴权。
     */
    SKIP
}
