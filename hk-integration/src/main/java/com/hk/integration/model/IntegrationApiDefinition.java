package com.hk.integration.model;

import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationPageType;

/**
 * 第三方接口定义信息。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationApiDefinition {
    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 第三方接口编码。
     */
    private String apiCode;

    /**
     * 第三方接口名称。
     */
    private String apiName;

    /**
     * 第三方接口调用方向。
     */
    private IntegrationDirection direction;

    /**
     * 第三方接口请求方式。
     */
    private String requestMethod;

    /**
     * 第三方接口请求路径。
     */
    private String requestPath;

    /**
     * 第三方系统基础地址。
     */
    private String baseUrl;

    /**
     * 主动访问分页类型。
     */
    private IntegrationPageType pageType = IntegrationPageType.NONE;

    /**
     * 主动拉取接口执行顺序。
     */
    private Integer sortOrder = 0;

    /**
     * 接口是否启用。
     */
    private boolean enabled = true;

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getApiCode() {
        return apiCode;
    }

    public void setApiCode(String apiCode) {
        this.apiCode = apiCode;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public IntegrationDirection getDirection() {
        return direction;
    }

    public void setDirection(IntegrationDirection direction) {
        this.direction = direction;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public void setRequestPath(String requestPath) {
        this.requestPath = requestPath;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public IntegrationPageType getPageType() {
        return pageType;
    }

    public void setPageType(IntegrationPageType pageType) {
        this.pageType = pageType;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
