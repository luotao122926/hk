package com.hk.integration.enums;

/**
 * 第三方接口鉴权类型。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public enum IntegrationAuthType {
    /**
     * 不启用鉴权。
     */
    NONE,

    /**
     * 固定 Token 鉴权。
     */
    TOKEN,

    /**
     * API Key 鉴权。
     */
    API_KEY,

    /**
     * 签名鉴权。
     */
    SIGN,

    /**
     * Basic 鉴权。
     */
    BASIC,

    /**
     * OAuth2 鉴权。
     */
    OAUTH2
}
