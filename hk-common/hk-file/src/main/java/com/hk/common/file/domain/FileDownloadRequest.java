package com.hk.common.file.domain;

import com.hk.common.file.enums.FileStorageEnum;

/**
 * 文件下载请求。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileDownloadRequest {
    /**
     * 文件存储唯一标识。
     */
    private String fileKey;

    /**
     * 文件访问地址。
     */
    private String fileUrl;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 文件业务存储目录。
     */
    private FileStorageEnum fileStorage;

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

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public FileStorageEnum getFileStorage() {
        return fileStorage;
    }

    public void setFileStorage(FileStorageEnum fileStorage) {
        this.fileStorage = fileStorage;
    }
}
