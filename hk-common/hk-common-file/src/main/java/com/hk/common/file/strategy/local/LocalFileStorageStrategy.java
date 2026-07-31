package com.hk.common.file.strategy.local;

import com.hk.common.core.utils.file.FileUtils;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;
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
    public FileStorageType getStorageType() {
        return FileStorageType.LOCAL;
    }

    @Override
    public FileInfo upload(FileUploadRequest request) throws Exception {
        MultipartFile file = validateUploadRequest(request);
        FileProperties.Local local = properties.getLocal();
        String fileKey = uploadLocalFile(local.getPath(), file, request.getFileStorage(), request.getTargetFileKey());
        return buildFileInfo(fileKey, file, joinUrl(local.getDomain(), local.getPrefix(), fileKey));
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
        String fileKey = validateDownloadRequest(request);
        String localFile = substringAfter(fileKey, properties.getLocal().getPrefix());
        if (hasText(localFile)) {
            return normalizeFileKey(trimLeadingSlash(localFile), request.getFileStorage());
        }
        return normalizeFileKey(trimLeadingSlash(fileKey), request.getFileStorage());
    }
}
