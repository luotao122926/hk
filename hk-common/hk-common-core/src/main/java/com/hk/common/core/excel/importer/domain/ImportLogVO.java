package com.hk.common.core.excel.importer.domain;

import com.hk.common.core.web.domain.BaseVO;

/**
 * 导入日志视图对象。
 *
 * @author hk
 * @date 2026-08-31 11:00:00
 */
public class ImportLogVO extends BaseVO {

    /**
     * 导入日志主键。
     */
    private Long importLogId;

    /**
     * 导入业务类型。
     */
    private String businessType;

    /**
     * 导入数据总条数。
     */
    private Integer totalCount;

    /**
     * 导入失败条数。
     */
    private Integer errorCount;

    /**
     * 导入成功条数。
     */
    private Integer successCount;

    /**
     * 导入错误明细。
     */
    private String errorLog;

    public Long getImportLogId() {
        return importLogId;
    }

    public void setImportLogId(Long value) {
        importLogId = value;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String value) {
        businessType = value;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer value) {
        totalCount = value;
    }

    public Integer getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(Integer value) {
        errorCount = value;
    }

    public Integer getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Integer value) {
        successCount = value;
    }

    public String getErrorLog() {
        return errorLog;
    }

    public void setErrorLog(String value) {
        errorLog = value;
    }
}
