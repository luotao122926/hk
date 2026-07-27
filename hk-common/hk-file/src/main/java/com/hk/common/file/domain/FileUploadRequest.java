package com.hk.common.file.domain;

import com.hk.common.file.enums.FileStorageEnum;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 文件上传请求。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileUploadRequest {
    /**
     * 表单上传文件对象。
     */
    private MultipartFile multipartFile;

    /**
     * 文件输入流。
     */
    private InputStream inputStream;

    /**
     * 文件原始名称。
     */
    private String originalName;

    /**
     * 文件内容类型。
     */
    private String contentType;

    /**
     * 文件字节大小。
     */
    private Long fileSize;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 文件业务存储目录。
     */
    private FileStorageEnum fileStorage;

    public MultipartFile getMultipartFile() {
        return multipartFile;
    }

    public void setMultipartFile(MultipartFile multipartFile) {
        this.multipartFile = multipartFile;
    }

    public InputStream getInputStream() {
        return inputStream;
    }

    public void setInputStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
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
