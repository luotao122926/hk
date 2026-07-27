package com.hk.common.file.domain;

import com.hk.common.file.enums.FileOperationType;

/**
 * 文件执行上下文。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileOperationContext {
    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 文件操作类型。
     */
    private FileOperationType operationType;

    /**
     * 操作人员名称。
     */
    private String operName;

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

    public String getOperName() {
        return operName;
    }

    public void setOperName(String operName) {
        this.operName = operName;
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
}
