package com.hk.integration.model;

import com.hk.integration.enums.IntegrationAuthStatus;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationLogStatus;

import java.time.LocalDateTime;

/**
 * 第三方接口接入访问日志记录。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationLogRecord {
    /**
     * 链路追踪标识。
     */
    private String traceId;

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 第三方接口编码。
     */
    private String apiCode;

    /**
     * 接口调用方向。
     */
    private IntegrationDirection direction;

    /**
     * 请求方式。
     */
    private String requestMethod;

    /**
     * 接口路径。
     */
    private String requestPath;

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
     * 当前页码。
     */
    private Integer pageNo;

    /**
     * 每页数量。
     */
    private Integer pageSize;

    /**
     * 总数据数量。
     */
    private Long totalCount;

    /**
     * 当前游标值。
     */
    private String cursorValue;

    /**
     * 日志执行状态。
     */
    private IntegrationLogStatus status;

    /**
     * 鉴权状态。
     */
    private IntegrationAuthStatus authStatus;

    /**
     * 鉴权异常说明。
     */
    private String authErrorMsg;

    /**
     * 调用方 IP 地址。
     */
    private String callerIp;

    /**
     * 请求报文。
     */
    private String requestBody;

    /**
     * 响应报文。
     */
    private String responseBody;

    /**
     * 异常说明。
     */
    private String errorMsg;

    /**
     * 开始时间。
     */
    private LocalDateTime startTime;

    /**
     * 结束时间。
     */
    private LocalDateTime endTime;

    /**
     * 执行耗时毫秒数。
     */
    private Long durationMs;

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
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

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public void setRequestPath(String requestPath) {
        this.requestPath = requestPath;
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

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }

    public String getCursorValue() {
        return cursorValue;
    }

    public void setCursorValue(String cursorValue) {
        this.cursorValue = cursorValue;
    }

    public IntegrationLogStatus getStatus() {
        return status;
    }

    public void setStatus(IntegrationLogStatus status) {
        this.status = status;
    }

    public IntegrationAuthStatus getAuthStatus() {
        return authStatus;
    }

    public void setAuthStatus(IntegrationAuthStatus authStatus) {
        this.authStatus = authStatus;
    }

    public String getAuthErrorMsg() {
        return authErrorMsg;
    }

    public void setAuthErrorMsg(String authErrorMsg) {
        this.authErrorMsg = authErrorMsg;
    }

    public String getCallerIp() {
        return callerIp;
    }

    public void setCallerIp(String callerIp) {
        this.callerIp = callerIp;
    }

    public String getRequestBody() {
        return requestBody;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(String responseBody) {
        this.responseBody = responseBody;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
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

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }
}
