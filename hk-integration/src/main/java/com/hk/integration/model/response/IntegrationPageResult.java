package com.hk.integration.model.response;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口分页访问结果。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationPageResult<T> {
    /**
     * 当前页数据列表。
     */
    private List<T> records = new ArrayList<>();

    /**
     * 当前页码。
     */
    private Integer pageNo;

    /**
     * 每页数量。
     */
    private Integer pageSize;

    /**
     * 总数量。
     */
    private Long total;

    /**
     * 是否存在下一页。
     */
    private Boolean hasNext = false;

    /**
     * 下一页游标。
     */
    private String nextCursor;

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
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

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public Boolean getHasNext() {
        return hasNext;
    }

    public void setHasNext(Boolean hasNext) {
        this.hasNext = hasNext;
    }

    public String getNextCursor() {
        return nextCursor;
    }

    public void setNextCursor(String nextCursor) {
        this.nextCursor = nextCursor;
    }
}
