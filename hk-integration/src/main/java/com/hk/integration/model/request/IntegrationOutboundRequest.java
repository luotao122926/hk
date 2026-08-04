package com.hk.integration.model.request;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 当前服务访问第三方接口的统一请求。
 *
 * @author hk
 * @date 2026-08-04 19:00:00
 */
public class IntegrationOutboundRequest {

    /**
     * 当前批次序号。
     */
    private Integer pageNo = 1;

    /**
     * 当前单批数据数量。
     */
    private Integer pageSize = 100;

    /**
     * 分批访问游标值。
     */
    private String cursor;

    /**
     * 增量访问开始时间。
     */
    private LocalDateTime startTime;

    /**
     * 增量访问结束时间。
     */
    private LocalDateTime endTime;

    /**
     * 是否拉取全部批次。
     */
    private Boolean pullAll = false;

    /**
     * 拉取、推送和请求组装使用的业务参数。
     */
    private Map<String, Object> parameters = new LinkedHashMap<>();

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

    public String getCursor() {
        return cursor;
    }

    public void setCursor(String cursor) {
        this.cursor = cursor;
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

    public Boolean getPullAll() {
        return pullAll;
    }

    public void setPullAll(Boolean pullAll) {
        this.pullAll = pullAll;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }
}
