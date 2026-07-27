package com.hk.integration.model;

import java.util.Map;

/**
 * 主动访问第三方接口上下文。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationOutboundContext {
    /**
     * 接口定义信息。
     */
    private IntegrationApiDefinition apiDefinition;

    /**
     * 分页请求参数。
     */
    private IntegrationPageRequest pageRequest;

    /**
     * 主动访问鉴权请求头。
     */
    private Map<String, String> authHeaders;

    /**
     * 主动访问鉴权查询参数。
     */
    private Map<String, String> authQueries;

    public IntegrationApiDefinition getApiDefinition() {
        return apiDefinition;
    }

    public void setApiDefinition(IntegrationApiDefinition apiDefinition) {
        this.apiDefinition = apiDefinition;
    }

    public IntegrationPageRequest getPageRequest() {
        return pageRequest;
    }

    public void setPageRequest(IntegrationPageRequest pageRequest) {
        this.pageRequest = pageRequest;
    }

    public Map<String, String> getAuthHeaders() {
        return authHeaders;
    }

    public void setAuthHeaders(Map<String, String> authHeaders) {
        this.authHeaders = authHeaders;
    }

    public Map<String, String> getAuthQueries() {
        return authQueries;
    }

    public void setAuthQueries(Map<String, String> authQueries) {
        this.authQueries = authQueries;
    }
}
