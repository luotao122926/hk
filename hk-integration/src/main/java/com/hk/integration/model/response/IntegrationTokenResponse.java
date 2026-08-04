package com.hk.integration.model.response;

import java.time.LocalDateTime;

/**
 * Token 签发、第三方 Token 调用和 Token 解析的统一响应。
 *
 * @author hk
 * @date 2026-08-04 20:00:00
 */
public class IntegrationTokenResponse {

    /**
     * 访问 Token。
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
     * Token 所属第三方系统编码。
     */
    private String channelCode;

    /**
     * Token 所属客户端应用标识。
     */
    private String appKey;

    /**
     * Token 签发时间。
     */
    private LocalDateTime issuedTime;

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

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getAppKey() {
        return appKey;
    }

    public void setAppKey(String appKey) {
        this.appKey = appKey;
    }

    public LocalDateTime getIssuedTime() {
        return issuedTime;
    }

    public void setIssuedTime(LocalDateTime issuedTime) {
        this.issuedTime = issuedTime;
    }

}
