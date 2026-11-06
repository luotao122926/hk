package com.hk.integration.model.request;

/**
 * 当前服务签发 Token 或访问第三方 Token 接口的统一请求。
 *
 * @author hk
 * @date 2026-08-04 19:00:00
 */
public class IntegrationTokenRequest {

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 第三方应用标识。
     */
    private String appKey;

    /**
     * 第三方应用密钥。
     */
    private String appSecret;

    /**
     * Token 调用地址。
     */
    private String tokenUrl;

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

}
