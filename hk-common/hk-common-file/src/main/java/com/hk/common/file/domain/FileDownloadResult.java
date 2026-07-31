package com.hk.common.file.domain;

import java.io.InputStream;

/**
 * 文件下载结果。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileDownloadResult {
    /**
     * 文件输入流。
     */
    private InputStream inputStream;

    /**
     * 文件下载地址。
     */
    private String downloadUrl;

    /**
     * 文件名称。
     */
    private String fileName;

    /**
     * 文件内容类型。
     */
    private String contentType;

    /**
     * 文件字节大小。
     */
    private Long fileSize;

    public InputStream getInputStream() {
        return inputStream;
    }

    public void setInputStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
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
