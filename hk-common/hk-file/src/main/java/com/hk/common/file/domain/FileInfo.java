package com.hk.common.file.domain;

/**
 * 文件存储结果信息。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileInfo {
    /**
     * 文件存储唯一标识。
     */
    private String fileKey;

    /**
     * 文件原始名称。
     */
    private String originalName;

    /**
     * 文件访问地址。
     */
    private String url;

    /**
     * 文件存储方式。
     */
    private String storageType;

    /**
     * 文件内容类型。
     */
    private String contentType;

    /**
     * 文件字节大小。
     */
    private Long fileSize;

    public String getFileKey() {
        return fileKey;
    }

    public void setFileKey(String fileKey) {
        this.fileKey = fileKey;
    }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
}
