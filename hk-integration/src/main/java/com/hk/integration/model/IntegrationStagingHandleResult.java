package com.hk.integration.model;

/**
 * 第三方接口中间表处理结果。
 *
 * @author hk
 * @date 2026-07-27 15:10:00
 */
public class IntegrationStagingHandleResult {
    /**
     * 中间表数据总数量。
     */
    private int totalCount;

    /**
     * 同步成功数量。
     */
    private int successCount;

    /**
     * 同步失败数量。
     */
    private int failCount;

    /**
     * 处理提示消息。
     */
    private String message;

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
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
