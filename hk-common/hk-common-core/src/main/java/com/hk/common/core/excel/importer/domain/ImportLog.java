package com.hk.common.core.excel.importer.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;

/**
 * 导入日志实体。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
@TableName(value = "sys_import_log", excludeProperty = {"status"})
public class ImportLog extends BaseEntity {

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

    public Integer getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(Integer errorCount) {
        this.errorCount = errorCount;
    }

    public Integer getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    public String getErrorLog() {
        return errorLog;
    }

    public void setErrorLog(String errorLog) {
        this.errorLog = errorLog;
    }
}
