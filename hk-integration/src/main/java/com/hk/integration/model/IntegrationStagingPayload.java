package com.hk.integration.model;

import com.hk.integration.enums.IntegrationDirection;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口中间表处理载荷。
 *
 * @author hk
 * @date 2026-07-27 15:10:00
 */
public class IntegrationStagingPayload {
    /**
     * 第三方接口定义。
     */
    private IntegrationApiDefinition apiDefinition;

    /**
     * 第三方接口调用方向。
     */
    private IntegrationDirection direction;

    /**
     * 本次请求唯一标识。
     */
    private String requestId;

    /**
     * 本次同步批次号。
     */
    private String batchNo;

    /**
     * 第三方原始报文。
     */
    private String rawPayload;

    /**
     * 主动拉取返回的数据列表。
     */
    private List<?> records = new ArrayList<>();

    public IntegrationApiDefinition getApiDefinition() {
        return apiDefinition;
    }

    public void setApiDefinition(IntegrationApiDefinition apiDefinition) {
        this.apiDefinition = apiDefinition;
    }

    public IntegrationDirection getDirection() {
        return direction;
    }

    public void setDirection(IntegrationDirection direction) {
        this.direction = direction;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    public void setRawPayload(String rawPayload) {
        this.rawPayload = rawPayload;
    }

    public List<?> getRecords() {
        return records;
    }

    public void setRecords(List<?> records) {
        this.records = records;
    }
}
