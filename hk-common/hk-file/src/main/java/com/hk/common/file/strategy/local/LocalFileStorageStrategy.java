package com.hk.common.file.strategy.local;

import com.hk.common.core.utils.file.FileUtils;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;
import com.hk.common.file.utils.FileUploadUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Path;

/**
 * 本地文件存储策略。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Component
public class LocalFileStorageStrategy extends AbstractFileStorageStrategy {
    /**
     * 公共文件组件配置属性。
     */
    private final FileProperties properties;

    /**
     * 创建本地文件存储策略。
     *
     * @param properties 公共文件组件配置属性
     */
    public LocalFileStorageStrategy(FileProperties properties) {
        this.properties = properties;
    }

    @Override
    public String getStorageType() {
        return FileStorageType.LOCAL.getCode();
    }

    @Override
    public FileInfo upload(FileUploadRequest request) throws Exception {
        MultipartFile file = request.getMultipartFile();
        if (file == null) {
            throw new IllegalArgumentException("本地文件上传仅支持 MultipartFile");
        }
        FileProperties.Local local = properties.getLocal();
        String fileKey = FileUploadUtils.upload(local.getPath(), file, request.getFileStorage());
        FileInfo fileInfo = new FileInfo();
        fileInfo.setFileKey(fileKey);
        fileInfo.setOriginalName(file.getOriginalFilename());
        fileInfo.setContentType(file.getContentType());
        fileInfo.setFileSize(file.getSize());
        fileInfo.setStorageType(getStorageType());
        fileInfo.setUrl(joinUrl(local.getDomain(), local.getPrefix(), fileKey));
        return fileInfo;
    }

    @Override
    public FileDownloadResult download(FileDownloadRequest request) throws Exception {
        String fileKey = resolveLocalFileKey(request);
        Path path = Path.of(properties.getLocal().getPath(), fileKey);
        InputStream inputStream = new FileInputStream(path.toFile());
        FileDownloadResult result = new FileDownloadResult();
        result.setInputStream(inputStream);
        result.setFileName(Path.of(fileKey).getFileName().toString());
        result.setDownloadUrl(joinUrl(properties.getLocal().getDomain(), properties.getLocal().getPrefix(), fileKey));
        result.setFileSize(path.toFile().length());
        return result;
    }

    @Override
    public void delete(String fileKey) {
        String localFile = substringAfter(fileKey, properties.getLocal().getPrefix());
        if (!hasText(localFile)) {
            localFile = fileKey;
        }
        FileUtils.deleteFile(Path.of(properties.getLocal().getPath(), localFile).toString());
    }

    /**
     * 解析本地文件存储标识。
     *
     * @param request 文件下载请求
     * @return 本地文件存储标识
     */
    private String resolveLocalFileKey(FileDownloadRequest request) {
        String fileKey = hasText(request.getFileKey()) ? request.getFileKey() : request.getFileUrl();
        String localFile = substringAfter(fileKey, properties.getLocal().getPrefix());
        if (hasText(localFile)) {
            return normalizeFileKey(trimLeadingSlash(localFile), request);
        }
        return normalizeFileKey(trimLeadingSlash(fileKey), request);
    }

    /**
     * 根据文件业务存储目录规范化文件标识。
     *
     * @param fileKey 文件存储唯一标识
     * @param request 文件下载请求
     * @return 规范化后的文件存储唯一标识
     */
    private String normalizeFileKey(String fileKey, FileDownloadRequest request) {
        String relativePath = trimLeadingSlash(request.getFileStorage().getRelativePath());
        if (fileKey.startsWith(relativePath + "/") || fileKey.startsWith(relativePath + "\\")) {
            return fileKey;
        }
        return relativePath + "/" + fileKey;
    }

    /**
     * 拼接文件访问地址。
     *
     * @param domain 文件访问域名
     * @param prefix 文件访问前缀
     * @param fileKey 文件存储唯一标识
     * @return 文件访问地址
     */
    private String joinUrl(String domain, String prefix, String fileKey) {
        String left = defaultString(domain) + defaultString(prefix);
        return trimTrailingSlash(left) + "/" + trimLeadingSlash(fileKey);
    }

    /**
     * 截取指定分隔符之后的字符串。
     *
     * @param value 原始字符串
     * @param separator 分隔符
     * @return 分隔符之后的字符串
     */
    private String substringAfter(String value, String separator) {
        if (!hasText(value) || !hasText(separator)) {
            return "";
        }
        int index = value.indexOf(separator);
        return index < 0 ? "" : value.substring(index + separator.length());
    }

    /**
     * 判断字符串是否存在有效文本。
     *
     * @param value 待判断字符串
     * @return 是否存在有效文本
     */
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * 获取非空字符串。
     *
     * @param value 原始字符串
     * @return 非空字符串
     */
    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    /**
     * 移除路径左侧斜杠。
     *
     * @param value 路径字符串
     * @return 移除左侧斜杠后的路径
     */
    private String trimLeadingSlash(String value) {
        if (value == null) {
            return "";
        }
        while (value.startsWith("/") || value.startsWith("\\")) {
            value = value.substring(1);
        }
        return value;
    }

    /**
     * 移除路径右侧斜杠。
     *
     * @param value 路径字符串
     * @return 移除右侧斜杠后的路径
     */
    private String trimTrailingSlash(String value) {
        if (value == null) {
            return "";
        }
        while (value.endsWith("/") || value.endsWith("\\")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }
}
