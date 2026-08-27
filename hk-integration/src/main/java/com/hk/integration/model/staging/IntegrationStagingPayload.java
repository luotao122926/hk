package com.hk.integration.model.staging;

import com.hk.integration.domain.IntegrationApiDefinition;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口中间表处理载荷。
 *
 * @author hk
 * @date 2026-08-04 18:00:00
 */
public class IntegrationStagingPayload {
    /**
     * 第三方接口定义。
     */
    private IntegrationApiDefinition apiDefinition;

    /**
     * 当前入站请求体，仅用于本次数据转换。
     */
    private String requestBody;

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

    public String getRequestBody() {
        return requestBody;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public List<?> getRecords() {
        return records;
    }

    public void setRecords(List<?> records) {
        this.records = records;
    }
}
