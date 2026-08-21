package com.hk.algorithm.support;

import org.jspecify.annotations.NonNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 基于磁盘路径的表单文件适配器，用于将本地临时归档交给 hk-common-file 上传。
 *
 * @author hk
 * @date 2026-07-29 09:31:17
 */
public class PathMultipartFile implements MultipartFile {

    /**
     * 源文件路径。
     */
    private final Path path;

    /**
     * 文件内容类型。
     */
    private final String contentType;

    /**
     * 创建基于磁盘路径的表单文件适配器。
     *
     * @param path        源文件路径
     * @param contentType 文件内容类型
     */
    public PathMultipartFile(Path path, String contentType) {
        this.path = path;
        this.contentType = contentType;
    }

    /**
     * 获取表单字段名称。
     *
     * @return 表单字段名称
     */
    @Override
    public @NonNull String getName() {
        return "file";
    }

    /**
     * 获取原始文件名称。
     *
     * @return 原始文件名称
     */
    @Override
    public String getOriginalFilename() {
        return path.getFileName().toString();
    }

    /**
     * 获取文件内容类型。
     *
     * @return 文件内容类型
     */
    @Override
    public String getContentType() {
        return contentType;
    }

    /**
     * 判断文件内容是否为空。
     *
     * @return 文件内容是否为空
     */
    @Override
    public boolean isEmpty() {
        return getSize() == 0L;
    }

    /**
     * 获取文件字节大小。
     *
     * @return 文件字节大小
     */
    @Override
    public long getSize() {
        try {
            return Files.size(path);
        } catch (IOException exception) {
            throw new IllegalStateException("读取文件大小失败: " + path, exception);
        }
    }

    /**
     * 读取全部文件字节。
     *
     * @return 文件字节内容
     * @throws IOException 文件读取失败时抛出
     */
    @Override
    public byte[] getBytes() throws IOException {
        return Files.readAllBytes(path);
    }

    /**
     * 打开文件输入流。
     *
     * @return 文件输入流
     * @throws IOException 文件读取失败时抛出
     */
    @Override
    public @NonNull InputStream getInputStream() throws IOException {
        return Files.newInputStream(path);
    }

    /**
     * 将文件复制到目标位置。
     *
     * @param destination 目标文件
     * @throws IOException 文件复制失败时抛出
     */
    @Override
    public void transferTo(File destination) throws IOException {
        transferTo(destination.toPath());
    }

    /**
     * 将文件复制到目标路径。
     *
     * @param destination 目标路径
     * @throws IOException 文件复制失败时抛出
     */
    @Override
    public void transferTo(Path destination) throws IOException {
        Path parent = destination.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.copy(path, destination, StandardCopyOption.REPLACE_EXISTING);
    }
}
