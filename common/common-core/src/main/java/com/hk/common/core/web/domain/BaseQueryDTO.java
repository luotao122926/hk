package com.hk.common.core.web.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 数据库实体公共查询条件，审计时间仅使用起止范围过滤。
 *
 * @author hk
 * @date 2026-11-02 11:00:00
 */
public class BaseQueryDTO extends BaseDTO {

    /**
     * 主键。
     */
    private Long id;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间范围起点，包含该时刻。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeStart;

    /**
     * 创建时间范围终点，包含该时刻。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间范围起点，包含该时刻。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeStart;

    /**
     * 更新时间范围终点，包含该时刻。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeEnd;

    /**
     * 获取主键。
     *
     * @return 主键
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置主键。
     *
     * @param id 主键
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取创建人。
     *
     * @return 创建人
     */
    public String getCreateBy() {
        return createBy;
    }

    /**
     * 设置创建人。
     *
     * @param createBy 创建人
     */
    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    /**
     * 获取创建时间起点。
     *
     * @return 创建时间起点
     */
    public Date getCreateTimeStart() {
        return createTimeStart;
    }

    /**
     * 设置创建时间起点。
     *
     * @param createTimeStart 创建时间起点
     */
    public void setCreateTimeStart(Date createTimeStart) {
        this.createTimeStart = createTimeStart;
    }

    /**
     * 获取创建时间终点。
     *
     * @return 创建时间终点
     */
    public Date getCreateTimeEnd() {
        return createTimeEnd;
    }

    /**
     * 设置创建时间终点。
     *
     * @param createTimeEnd 创建时间终点
     */
    public void setCreateTimeEnd(Date createTimeEnd) {
        this.createTimeEnd = createTimeEnd;
    }

    /**
     * 获取更新人。
     *
     * @return 更新人
     */
    public String getUpdateBy() {
        return updateBy;
    }

    /**
     * 设置更新人。
     *
     * @param updateBy 更新人
     */
    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    /**
     * 获取更新时间起点。
     *
     * @return 更新时间起点
     */
    public Date getUpdateTimeStart() {
        return updateTimeStart;
    }

    /**
     * 设置更新时间起点。
     *
     * @param updateTimeStart 更新时间起点
     */
    public void setUpdateTimeStart(Date updateTimeStart) {
        this.updateTimeStart = updateTimeStart;
    }

    /**
     * 获取更新时间终点。
     *
     * @return 更新时间终点
     */
    public Date getUpdateTimeEnd() {
        return updateTimeEnd;
    }

    /**
     * 设置更新时间终点。
     *
     * @param updateTimeEnd 更新时间终点
     */
    public void setUpdateTimeEnd(Date updateTimeEnd) {
        this.updateTimeEnd = updateTimeEnd;
    }

}
