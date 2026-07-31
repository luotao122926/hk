package com.hk.common.file.domain;

import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.enums.FileStorageType;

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

    /**
     * 文件服务器存储方式，为空时使用系统默认文件服务器。
     */
    private FileStorageType storageType;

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

    public FileStorageType getStorageType() {
        return storageType;
    }

    public void setStorageType(FileStorageType storageType) {
        this.storageType = storageType;
    }
}
