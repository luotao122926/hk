package com.hk.common.core.web.domain;

import java.io.Serializable;
import java.util.List;

/**
 * 下拉选项分页响应模型。
 *
 * @param <T> 选项值类型
 * @author hk
 * @date 2026-08-20 00:00:00
 */
public class LabelValuePage<T> implements Serializable {

    /**
     * 下拉选项数据。
     */
    private List<LabelValue<T>> rows;

    /**
     * 数据总数。
     */
    private long total;

    /**
     * 当前页码。
     */
    private int pageNum;

    /**
     * 每页条数。
     */
    private int pageSize;

    /**
     * 是否还有下一页。
     */
    private boolean hasMore;

    /**
     * 获取下拉选项数据。
     */
    public List<LabelValue<T>> getRows() {
        return rows;
    }

    /**
     * 设置下拉选项数据。
     */
    public void setRows(List<LabelValue<T>> rows) {
        this.rows = rows;
    }

    /**
     * 获取数据总数。
     */
    public long getTotal() {
        return total;
    }

    /**
     * 设置数据总数。
     */
    public void setTotal(long total) {
        this.total = total;
    }

    /**
     * 获取当前页码。
     */
    public int getPageNum() {
        return pageNum;
    }

    /**
     * 设置当前页码。
     */
    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    /**
     * 获取每页条数。
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * 设置每页条数。
     */
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    /**
     * 获取是否还有下一页。
     */
    public boolean isHasMore() {
        return hasMore;
    }

    /**
     * 设置是否还有下一页。
     */
    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }
}
