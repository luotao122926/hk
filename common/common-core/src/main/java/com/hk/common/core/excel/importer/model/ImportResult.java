package com.hk.common.core.excel.importer.model;

/**
 * 导入结果
 */
public class ImportResult {

    /**
     * 业务类型。
     */
    private String businessType;

    /**
     * 数据总条数。
     */
    private Integer totalCount;

    /**
     * 成功条数。
     */
    private Integer successCount;

    /**
     * 失败条数。
     */
    private Integer errorCount;

    /**
     * 导入错误明细。
     */
    private String errorLog;

    /**
     * 处理结果说明。
     */
    private String message;

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    public Integer getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(Integer errorCount) {
        this.errorCount = errorCount;
    }

    public String getErrorLog() {
        return errorLog;
    }

    public void setErrorLog(String errorLog) {
        this.errorLog = errorLog;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
