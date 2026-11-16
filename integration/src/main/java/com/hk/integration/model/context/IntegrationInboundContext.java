package com.hk.integration.model.context;

import com.hk.integration.domain.IntegrationApiDefinition;

import java.util.Map;

/**
 * 第三方对外接入上下文。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationInboundContext {

    /**
     * 接口定义信息。
     */
    private IntegrationApiDefinition apiDefinition;

    /**
     * 请求报文内容。
     */
    private String requestBody;

    /**
     * 请求头参数。
     */
    private Map<String, String> headers;

    /**
     * 调用方 IP 地址。
     */
    private String callerIp;

    public IntegrationApiDefinition getApiDefinition() {
        return apiDefinition;
    }

    public void setApiDefinition(IntegrationApiDefinition apiDefinition) {
        this.apiDefinition = apiDefinition;
    }

    public String getRequestBody() {
        return requestBody;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public String getCallerIp() {
        return callerIp;
    }

    public void setCallerIp(String callerIp) {
        this.callerIp = callerIp;
    }
}
