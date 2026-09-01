package com.hk.common.file.log;

import com.hk.common.core.web.domain.BaseDTO;

/**
 * 文件操作日志查询条件。
 *
 * @author hk
 * @date 2026-08-31 11:40:00
 */
public class FileOperationLogQuery extends BaseDTO {
    /**
     * 业务类型。
     */
    private String businessType;
    /**
     * 文件操作类型。
     */
    private String operationType;
    /**
     * 文件操作状态。
     */
    private String status;
    /**
     * 文件存储方式。
     */
    private String storageType;

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String value) {
        businessType = value;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String value) {
        operationType = value;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String value) {
        status = value;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String value) {
        storageType = value;
    }
}
