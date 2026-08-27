package com.hk.integration.model.context;

import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.model.request.IntegrationAssembledRequest;
import com.hk.integration.model.request.IntegrationOutboundRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * 当前服务访问第三方接口的统一上下文。
 *
 * @author hk
 * @date 2026-08-04 18:30:00
 */
public class IntegrationOutboundContext {
    /**
     * 接口定义信息。
     */
    private IntegrationApiDefinition apiDefinition;

    /**
     * 当前服务访问第三方接口的请求参数。
     */
    private IntegrationOutboundRequest request;

    /**
     * 当前批次待推送数据。
     */
    private List<?> records = new ArrayList<>();

    /**
     * 当前推送批次序号。
     */
    private Integer batchNo;

    /**
     * 当前推送单批数据数量。
     */
    private Integer batchSize;

    /**
     * 主动访问鉴权配置。
     */
    private IntegrationAuthDefinition authDefinition;

    /**
     * 根据接口配置组装后的请求参数。
     */
    private IntegrationAssembledRequest assembledRequest;

    public IntegrationApiDefinition getApiDefinition() {
        return apiDefinition;
    }

    public void setApiDefinition(IntegrationApiDefinition apiDefinition) {
        this.apiDefinition = apiDefinition;
    }

    public IntegrationOutboundRequest getRequest() {
        return request;
    }

    public void setRequest(IntegrationOutboundRequest request) {
        this.request = request;
    }

    public List<?> getRecords() {
        return records;
    }

    public void setRecords(List<?> records) {
        this.records = records;
    }

    public Integer getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(Integer batchNo) {
        this.batchNo = batchNo;
    }

    public Integer getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(Integer batchSize) {
        this.batchSize = batchSize;
    }

    public IntegrationAuthDefinition getAuthDefinition() {
        return authDefinition;
    }

    public void setAuthDefinition(IntegrationAuthDefinition authDefinition) {
        this.authDefinition = authDefinition;
    }

    public IntegrationAssembledRequest getAssembledRequest() {
        return assembledRequest;
    }

    public void setAssembledRequest(IntegrationAssembledRequest assembledRequest) {
        this.assembledRequest = assembledRequest;
    }
}
