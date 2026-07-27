package com.hk.integration.model;

import java.time.LocalDateTime;

/**
 * 第三方接口分页访问请求。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationPageRequest {
    /**
     * 当前页码。
     */
    private Integer pageNo = 1;

    /**
     * 每页数量。
     */
    private Integer pageSize = 100;

    /**
     * 游标值。
     */
    private String cursor;

    /**
     * 增量开始时间。
     */
    private LocalDateTime startTime;

    /**
     * 增量结束时间。
     */
    private LocalDateTime endTime;

    /**
     * 是否拉取全部分页。
     */
    private Boolean pullAll = false;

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
}
