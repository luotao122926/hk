package com.hk.integration.model.request;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 根据第三方接口配置组装后的请求参数。
 *
 * @author hk
 * @date 2026-08-03 16:50:15
 */
public class IntegrationAssembledRequest {

    /**
     * 请求头参数。
     */
    private Map<String, String> headers = new LinkedHashMap<>();

    /**
     * 查询参数。
     */
    private Map<String, String> queries = new LinkedHashMap<>();

    /**
     * 请求体参数。
     */
    private Map<String, Object> body = new LinkedHashMap<>();

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public Map<String, String> getQueries() {
        return queries;
    }

    public void setQueries(Map<String, String> queries) {
        this.queries = queries;
    }

    public Map<String, Object> getBody() {
        return body;
    }

    public void setBody(Map<String, Object> body) {
        this.body = body;
    }
}
