package com.hk.common.core.excel.importer.domain;

import com.hk.common.core.web.domain.BaseQueryDTO;

/**
 * 导入日志查询条件。
 *
 * @author hk
 * @date 2026-08-31 11:00:00
 */
public class ImportLogQuery extends BaseQueryDTO {

    /**
     * 导入业务类型。
     */
    private String businessType;

    /**
     * 导入总条数。
     */
    private Integer totalCount;

    /**
     * 导入成功条数。
     */
    private Integer successCount;

    /**
     * 导入失败条数。
     */
    private Integer errorCount;

    /**
     * 错误明细关键词。
     */
    private String errorLog;

    /**
     * 获取导入业务类型。
     *
     * @return 导入业务类型
     */
    public String getBusinessType() {
        return businessType;
    }

    /**
     * 设置导入业务类型。
     *
     * @param businessType 导入业务类型
     */
    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    /**
     * 获取导入总条数。
     *
     * @return 导入总条数
     */
    public Integer getTotalCount() {
        return totalCount;
    }

    /**
     * 设置导入总条数。
     *
     * @param totalCount 导入总条数
     */
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    /**
     * 获取导入成功条数。
     *
     * @return 导入成功条数
     */
    public Integer getSuccessCount() {
        return successCount;
    }

    /**
     * 设置导入成功条数。
     *
     * @param successCount 导入成功条数
     */
    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    /**
     * 获取导入失败条数。
     *
     * @return 导入失败条数
     */
    public Integer getErrorCount() {
        return errorCount;
    }

    /**
     * 设置导入失败条数。
     *
     * @param errorCount 导入失败条数
     */
    public void setErrorCount(Integer errorCount) {
        this.errorCount = errorCount;
    }

    /**
     * 获取错误明细关键词。
     *
     * @return 错误明细关键词
     */
    public String getErrorLog() {
        return errorLog;
    }

    /**
     * 设置错误明细关键词。
     *
     * @param errorLog 错误明细关键词
     */
    public void setErrorLog(String errorLog) {
        this.errorLog = errorLog;
    }

}
