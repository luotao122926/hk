package com.hk.integration.model;

import java.time.LocalDateTime;

/**
 * 第三方 Token 调用响应。
 *
 * @author hk
 * @date 2026-07-27 10:30:00
 */
public class IntegrationTokenResponse {
    /**
     * 第三方访问 Token。
     */
    private String accessToken;

    /**
     * Token 类型前缀。
     */
    private String tokenPrefix;

    /**
     * Token 过期时间。
     */
    private LocalDateTime expireTime;

    /**
     * 第三方原始响应报文。
     */
    private String rawResponse;

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenPrefix() {
        return tokenPrefix;
    }

    public void setTokenPrefix(String tokenPrefix) {
        this.tokenPrefix = tokenPrefix;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }
}
