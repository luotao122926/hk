package com.hk.common.file.multipart;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * 输入流上传文件适配器，将非表单输入流接入统一文件上传策略。
 *
 * @author hk
 * @date 2026-08-02 10:00:00
 */
public final class InputStreamMultipartFile implements MultipartFile {

    /**
     * 文件原始名称。
     */
    private final String originalFilename;

    /**
     * 文件内容类型。
     */
    private final String contentType;

    /**
     * 文件字节大小。
     */
    private final long size;

    /**
     * 文件输入流。
     */
    private final InputStream inputStream;

    /**
     * 创建输入流上传文件适配器。
     *
     * @param originalFilename 文件原始名称
     * @param contentType      文件内容类型
     * @param size             文件字节大小
     * @param inputStream      文件输入流
     */
    public InputStreamMultipartFile(String originalFilename, String contentType, long size, InputStream inputStream) {
        this.originalFilename = Objects.requireNonNull(originalFilename, "文件原始名称不能为空");
        this.contentType = contentType;
        this.size = size;
        this.inputStream = Objects.requireNonNull(inputStream, "文件输入流不能为空");
    }

    @Override
    public String getName() {
        return originalFilename;
    }

    @Override
    public String getOriginalFilename() {
        return originalFilename;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public long getSize() {
        return size;
    }

    @Override
    public byte[] getBytes() throws IOException {
        return inputStream.readAllBytes();
    }

    @Override
    public InputStream getInputStream() {
        return inputStream;
    }

    @Override
    public void transferTo(File destination) throws IOException {
        Objects.requireNonNull(destination, "目标文件不能为空");
        Files.copy(inputStream, destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }
}
