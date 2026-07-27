package com.hk.common.file.log;

import com.hk.common.file.enums.FileOperationStatus;
import com.hk.common.file.enums.FileOperationType;

/**
 * 文件操作日志对象。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileOperationLog {
    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 文件操作类型。
     */
    private FileOperationType operationType;

    /**
     * 文件操作状态。
     */
    private FileOperationStatus status;

    /**
     * 文件存储方式。
     */
    private String storageType;

    /**
     * 文件下载方式。
     */
    private String downloadType;

    /**
     * 文件名称。
     */
    private String fileName;

    /**
     * 文件存储唯一标识。
     */
    private String fileKey;

    /**
     * 文件访问地址。
     */
    private String fileUrl;

    /**
     * 文件字节大小。
     */
    private Long fileSize;

    /**
     * 数据总数量。
     */
    private Integer totalCount;

    /**
     * 成功数据数量。
     */
    private Integer successCount;

    /**
     * 失败数据数量。
     */
    private Integer errorCount;

    /**
     * 错误消息。
     */
    private String errorMessage;

    /**
     * 执行耗时毫秒数。
     */
    private Long costTime;

    /**
     * 操作人员名称。
     */
    private String operName;

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public FileOperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(FileOperationType operationType) {
        this.operationType = operationType;
    }

    public FileOperationStatus getStatus() {
        return status;
    }

    public void setStatus(FileOperationStatus status) {
        this.status = status;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public String getDownloadType() {
        return downloadType;
    }

    public void setDownloadType(String downloadType) {
        this.downloadType = downloadType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileKey() {
        return fileKey;
    }

    public void setFileKey(String fileKey) {
        this.fileKey = fileKey;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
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

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Long getCostTime() {
        return costTime;
    }

    public void setCostTime(Long costTime) {
        this.costTime = costTime;
    }

    public String getOperName() {
        return operName;
    }

    public void setOperName(String operName) {
        this.operName = operName;
    }
}
