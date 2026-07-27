package com.hk.integration.model;

import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationTokenPosition;

import java.time.LocalDateTime;

/**
 * 第三方接口鉴权定义信息。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationAuthDefinition {
    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 鉴权方向。
     */
    private IntegrationDirection direction;

    /**
     * 鉴权类型。
     */
    private IntegrationAuthType authType = IntegrationAuthType.TOKEN;

    /**
     * Token 参数名称。
     */
    private String tokenName = "Authorization";

    /**
     * Token 参数值。
     */
    private String tokenValue;

    /**
     * Token 前缀。
     */
    private String tokenPrefix;

    /**
     * Token 放置位置。
     */
    private IntegrationTokenPosition tokenPosition = IntegrationTokenPosition.HEADER;

    /**
     * 第三方应用标识。
     */
    private String appKey;

    /**
     * 第三方应用密钥。
     */
    private String appSecret;

    /**
     * 主动访问获取 Token 的地址。
     */
    private String tokenUrl;

    /**
     * Token 过期时间。
     */
    private LocalDateTime expireTime;

    /**
     * 鉴权配置是否启用。
     */
    private boolean enabled = true;

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public IntegrationDirection getDirection() {
        return direction;
    }

    public void setDirection(IntegrationDirection direction) {
        this.direction = direction;
    }

    public IntegrationAuthType getAuthType() {
        return authType;
    }

    public void setAuthType(IntegrationAuthType authType) {
        this.authType = authType;
    }

    public String getTokenName() {
        return tokenName;
    }

    public void setTokenName(String tokenName) {
        this.tokenName = tokenName;
    }

    public String getTokenValue() {
        return tokenValue;
    }

    public void setTokenValue(String tokenValue) {
        this.tokenValue = tokenValue;
    }

    public String getTokenPrefix() {
        return tokenPrefix;
    }

    public void setTokenPrefix(String tokenPrefix) {
        this.tokenPrefix = tokenPrefix;
    }

    public IntegrationTokenPosition getTokenPosition() {
        return tokenPosition;
    }

    public void setTokenPosition(IntegrationTokenPosition tokenPosition) {
        this.tokenPosition = tokenPosition;
    }

    public String getAppKey() {
        return appKey;
    }

    public void setAppKey(String appKey) {
        this.appKey = appKey;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public String getTokenUrl() {
        return tokenUrl;
    }

    public void setTokenUrl(String tokenUrl) {
        this.tokenUrl = tokenUrl;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
