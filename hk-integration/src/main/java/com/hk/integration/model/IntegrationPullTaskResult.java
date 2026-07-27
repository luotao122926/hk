package com.hk.integration.model;

import com.hk.integration.enums.IntegrationPullTaskStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口异步拉取任务结果。
 *
 * @author hk
 * @date 2026-07-27 16:00:00
 */
public class IntegrationPullTaskResult {
    /**
     * 异步拉取任务标识。
     */
    private String taskId;

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 异步拉取任务状态。
     */
    private IntegrationPullTaskStatus status = IntegrationPullTaskStatus.PENDING;

    /**
     * 当前执行的第三方接口编码。
     */
    private String currentApiCode;

    /**
     * 计划执行接口数量。
     */
    private int totalApiCount;

    /**
     * 已执行接口数量。
     */
    private int finishedApiCount;

    /**
     * 成功接口数量。
     */
    private int successApiCount;

    /**
     * 失败接口数量。
     */
    private int failApiCount;

    /**
     * 请求数据总数量。
     */
    private int requestCount;

    /**
     * 成功数据总数量。
     */
    private int successCount;

    /**
     * 失败数据总数量。
     */
    private int failCount;

    /**
     * 任务错误消息。
     */
    private String errorMessage;

    /**
     * 各接口执行结果列表。
     */
    private List<IntegrationPullApiResult> apiResults = new ArrayList<>();

    /**
     * 任务开始时间。
     */
    private LocalDateTime startTime;

    /**
     * 任务结束时间。
     */
    private LocalDateTime endTime;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public IntegrationPullTaskStatus getStatus() {
        return status;
    }

    public void setStatus(IntegrationPullTaskStatus status) {
        this.status = status;
    }

    public String getCurrentApiCode() {
        return currentApiCode;
    }

    public void setCurrentApiCode(String currentApiCode) {
        this.currentApiCode = currentApiCode;
    }

    public int getTotalApiCount() {
        return totalApiCount;
    }

    public void setTotalApiCount(int totalApiCount) {
        this.totalApiCount = totalApiCount;
    }

    public int getFinishedApiCount() {
        return finishedApiCount;
    }

    public void setFinishedApiCount(int finishedApiCount) {
        this.finishedApiCount = finishedApiCount;
    }

    public int getSuccessApiCount() {
        return successApiCount;
    }

    public void setSuccessApiCount(int successApiCount) {
        this.successApiCount = successApiCount;
    }

    public int getFailApiCount() {
        return failApiCount;
    }

    public void setFailApiCount(int failApiCount) {
        this.failApiCount = failApiCount;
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

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public List<IntegrationPullApiResult> getApiResults() {
        return apiResults;
    }

    public void setApiResults(List<IntegrationPullApiResult> apiResults) {
        this.apiResults = apiResults;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    /**
     * 第三方单接口拉取结果。
     *
     * @author hk
     * @date 2026-07-27 16:00:00
     */
    public static class IntegrationPullApiResult {
        /**
         * 第三方接口编码。
         */
        private String apiCode;

        /**
         * 第三方接口名称。
         */
        private String apiName;

        /**
         * 接口执行顺序。
         */
        private Integer sortOrder;

        /**
         * 接口执行是否成功。
         */
        private boolean success;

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
         * 错误消息。
         */
        private String errorMessage;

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

        public Integer getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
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

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
