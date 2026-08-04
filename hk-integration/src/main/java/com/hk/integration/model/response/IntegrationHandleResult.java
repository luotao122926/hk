package com.hk.integration.model.response;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口数据处理和推送汇总的统一结果。
 *
 * @author hk
 * @date 2026-08-04 20:00:00
 */
public class IntegrationHandleResult {
    /**
     * 请求数据数量。
     */
    private int requestCount;

    /**
     * 成功数据数量。
     */
    private int successCount;

    /**
     * 失败数据数量。
     */
    private int failCount;

    /**
     * 处理提示消息。
     */
    private String message;

    /**
     * 本次处理是否成功。
     */
    private boolean success;

    /**
     * 第三方接口业务状态码。
     */
    private String thirdPartyCode;

    /**
     * 计划处理批次数。
     */
    private int totalBatchCount;

    /**
     * 成功处理批次数。
     */
    private int successBatchCount;

    /**
     * 失败处理批次数。
     */
    private int failBatchCount;

    /**
     * 各批次处理结果。
     */
    private List<IntegrationHandleResult> batchResults = new ArrayList<>();

    /**
     * 创建全部成功的处理结果。
     *
     * @param count 成功处理数据数量
     * @return 处理结果
     */
    public static IntegrationHandleResult success(int count) {
        IntegrationHandleResult result = new IntegrationHandleResult();
        result.setRequestCount(count);
        result.setSuccessCount(count);
        result.setFailCount(0);
        result.setSuccess(true);
        result.setMessage("处理成功");
        return result;
    }

    public int getRequestCount() {
        return requestCount;
    }

    public void setRequestCount(int requestCount) {
        this.requestCount = requestCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public void setFailCount(int failCount) {
        this.failCount = failCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getThirdPartyCode() {
        return thirdPartyCode;
    }

    public void setThirdPartyCode(String thirdPartyCode) {
        this.thirdPartyCode = thirdPartyCode;
    }

    public int getTotalBatchCount() {
        return totalBatchCount;
    }

    public void setTotalBatchCount(int totalBatchCount) {
        this.totalBatchCount = totalBatchCount;
    }

    public int getSuccessBatchCount() {
        return successBatchCount;
    }

    public void setSuccessBatchCount(int successBatchCount) {
        this.successBatchCount = successBatchCount;
    }

    public int getFailBatchCount() {
        return failBatchCount;
    }

    public void setFailBatchCount(int failBatchCount) {
        this.failBatchCount = failBatchCount;
    }

    public List<IntegrationHandleResult> getBatchResults() {
        return batchResults;
    }

    public void setBatchResults(List<IntegrationHandleResult> batchResults) {
        this.batchResults = batchResults;
    }
}
