package com.hk.integration.model;

import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationStagingStatus;

import java.time.LocalDateTime;

/**
 * 第三方接口中间表公共基础对象。
 *
 * @author hk
 * @date 2026-07-27 15:10:00
 */
public abstract class BaseIntegrationStaging {
    /**
     * 中间表数据主键。
     */
    private Long stagingId;

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 第三方接口编码。
     */
    private String apiCode;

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
     * 第三方数据唯一键。
     */
    private String sourceKey;

    /**
     * 第三方原始报文。
     */
    private String rawPayload;

    /**
     * 中间表同步状态。
     */
    private IntegrationStagingStatus syncStatus;

    /**
     * 同步重试次数。
     */
    private Integer retryCount;

    /**
     * 同步错误消息。
     */
    private String errorMessage;

    /**
     * 数据接收时间。
     */
    private LocalDateTime receivedTime;

    /**
     * 数据同步业务表时间。
     */
    private LocalDateTime syncedTime;

    public Long getStagingId() {
        return stagingId;
    }

    public void setStagingId(Long stagingId) {
        this.stagingId = stagingId;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getApiCode() {
        return apiCode;
    }

    public void setApiCode(String apiCode) {
        this.apiCode = apiCode;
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

    public String getSourceKey() {
        return sourceKey;
    }

    public void setSourceKey(String sourceKey) {
        this.sourceKey = sourceKey;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    public void setRawPayload(String rawPayload) {
        this.rawPayload = rawPayload;
    }

    public IntegrationStagingStatus getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(IntegrationStagingStatus syncStatus) {
        this.syncStatus = syncStatus;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(LocalDateTime receivedTime) {
        this.receivedTime = receivedTime;
    }

    public LocalDateTime getSyncedTime() {
        return syncedTime;
    }

    public void setSyncedTime(LocalDateTime syncedTime) {
        this.syncedTime = syncedTime;
    }
}
