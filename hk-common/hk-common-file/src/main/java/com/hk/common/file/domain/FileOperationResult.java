package com.hk.common.file.domain;

import com.hk.common.file.enums.FileOperationStatus;

/**
 * 文件执行结果。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileOperationResult {
    /**
     * 文件操作状态。
     */
    private FileOperationStatus status;

    /**
     * 执行耗时毫秒数。
     */
    private Long costTime;

    /**
     * 错误消息。
     */
    private String errorMessage;

    public FileOperationStatus getStatus() {
        return status;
    }

    public void setStatus(FileOperationStatus status) {
        this.status = status;
    }

    public Long getCostTime() {
        return costTime;
    }

    public void setCostTime(Long costTime) {
        this.costTime = costTime;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
