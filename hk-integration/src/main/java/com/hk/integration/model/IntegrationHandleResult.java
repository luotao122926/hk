package com.hk.integration.model;

/**
 * 第三方接口数据处理结果。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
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

    public static IntegrationHandleResult success(int count) {
        IntegrationHandleResult result = new IntegrationHandleResult();
        result.setRequestCount(count);
        result.setSuccessCount(count);
        result.setFailCount(0);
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
}
