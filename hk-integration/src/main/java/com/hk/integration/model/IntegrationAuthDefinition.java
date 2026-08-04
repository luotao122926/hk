package com.hk.integration.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationParameterPosition;

import java.time.LocalDateTime;

/**
 * 第三方接口鉴权定义信息。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
@TableName("sys_integration_auth")
public class IntegrationAuthDefinition extends BaseEntity {

    /**
     * 第三方接口鉴权配置标识。
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 鉴权方向。
     */
    @TableField("auth_direction")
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
    private IntegrationParameterPosition tokenPosition = IntegrationParameterPosition.HEADER;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public IntegrationParameterPosition getTokenPosition() {
        return tokenPosition;
    }

    public void setTokenPosition(IntegrationParameterPosition tokenPosition) {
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
