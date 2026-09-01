package com.hk.common.file.log;

import com.hk.common.core.web.domain.BaseVO;

/**
 * 文件操作日志视图对象。
 *
 * @author hk
 * @date 2026-08-31 11:40:00
 */
public class FileOperationLogVO extends BaseVO {
    /**
     * 文件日志主键。
     */
    private Long fileLogId;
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
    /**
     * 文件名称。
     */
    private String fileName;
    /**
     * 文件标识。
     */
    private String fileKey;
    /**
     * 文件大小。
     */
    private Long fileSize;
    /**
     * 执行耗时。
     */
    private Long costTime;

    public Long getFileLogId() {
        return fileLogId;
    }

    public void setFileLogId(Long value) {
        fileLogId = value;
    }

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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String value) {
        fileName = value;
    }

    public String getFileKey() {
        return fileKey;
    }

    public void setFileKey(String value) {
        fileKey = value;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long value) {
        fileSize = value;
    }

    public Long getCostTime() {
        return costTime;
    }

    public void setCostTime(Long value) {
        costTime = value;
    }
}
