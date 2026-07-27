package com.hk.common.file.strategy.minio;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;
import com.hk.common.file.utils.FileUploadUtils;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * MinIO 文件存储策略。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Component
@ConditionalOnProperty(prefix = "hk.file", name = "storage-type", havingValue = "minio")
public class MinioFileStorageStrategy extends AbstractFileStorageStrategy {
    /**
     * 公共文件组件配置属性。
     */
    private final FileProperties properties;

    /**
     * MinIO 客户端提供器。
     */
    private final ObjectProvider<MinioClient> minioClientProvider;

    /**
     * 创建 MinIO 文件存储策略。
     *
     * @param properties 公共文件组件配置属性
     * @param minioClientProvider MinIO 客户端提供器
     */
    public MinioFileStorageStrategy(FileProperties properties, ObjectProvider<MinioClient> minioClientProvider) {
        this.properties = properties;
        this.minioClientProvider = minioClientProvider;
    }

    @Override
    public String getStorageType() {
        return FileStorageType.MINIO.getCode();
    }

    @Override
    public FileInfo upload(FileUploadRequest request) throws Exception {
        MultipartFile file = request.getMultipartFile();
        if (file == null) {
            throw new IllegalArgumentException("MinIO 文件上传仅支持 MultipartFile");
        }
        String fileKey = FileUploadUtils.extractFilename(file, request.getFileStorage());
        try (InputStream inputStream = file.getInputStream()) {
            getClient().putObject(PutObjectArgs.builder()
                    .bucket(properties.getMinio().getBucketName())
                    .object(fileKey)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        }
        FileInfo fileInfo = new FileInfo();
        fileInfo.setFileKey(fileKey);
        fileInfo.setOriginalName(file.getOriginalFilename());
        fileInfo.setContentType(file.getContentType());
        fileInfo.setFileSize(file.getSize());
        fileInfo.setStorageType(getStorageType());
        fileInfo.setUrl(joinUrl(resolveMinioDomain(), properties.getMinio().getBucketName(), fileKey));
        return fileInfo;
    }

    @Override
    public FileDownloadResult download(FileDownloadRequest request) throws Exception {
        String fileKey = resolveObjectName(request);
        GetObjectResponse response = getClient().getObject(GetObjectArgs.builder()
                .bucket(properties.getMinio().getBucketName())
                .object(fileKey)
                .build());
        FileDownloadResult result = new FileDownloadResult();
        result.setInputStream(response);
        result.setFileName(fileKey);
        result.setDownloadUrl(joinUrl(resolveMinioDomain(), properties.getMinio().getBucketName(), fileKey));
        return result;
    }

    @Override
    public void delete(String fileKey) throws Exception {
        getClient().removeObject(RemoveObjectArgs.builder()
                .bucket(properties.getMinio().getBucketName())
                .object(resolveObjectName(fileKey))
                .build());
    }

    /**
     * 获取 MinIO 客户端。
     *
     * @return MinIO 客户端
     */
    private MinioClient getClient() {
        MinioClient client = minioClientProvider.getIfAvailable();
        if (client == null) {
            throw new ServiceException("MinIO 客户端未配置");
        }
        return client;
    }

    /**
     * 解析 MinIO 对象名称。
     *
     * @param request 文件下载请求
     * @return MinIO 对象名称
     */
    private String resolveObjectName(FileDownloadRequest request) {
        String fileKey = hasText(request.getFileKey()) ? request.getFileKey() : request.getFileUrl();
        return normalizeObjectName(resolveObjectName(fileKey), request);
    }

    /**
     * 根据文件业务存储目录规范化对象名称。
     *
     * @param objectName MinIO 对象名称
     * @param request 文件下载请求
     * @return 规范化后的 MinIO 对象名称
     */
    private String normalizeObjectName(String objectName, FileDownloadRequest request) {
        String relativePath = request.getFileStorage().getRelativePath();
        while (relativePath.startsWith("/") || relativePath.startsWith("\\")) {
            relativePath = relativePath.substring(1);
        }
        while (relativePath.endsWith("/") || relativePath.endsWith("\\")) {
            relativePath = relativePath.substring(0, relativePath.length() - 1);
        }
        if (objectName.startsWith(relativePath + "/") || objectName.startsWith(relativePath + "\\")) {
            return objectName;
        }
        return relativePath + "/" + objectName;
    }

    /**
     * 解析 MinIO 对象名称。
     *
     * @param fileKey 文件存储唯一标识或文件访问地址
     * @return MinIO 对象名称
     */
    private String resolveObjectName(String fileKey) {
        String objectName = substringAfter(fileKey, properties.getMinio().getBucketName() + "/");
        if (!hasText(objectName)) {
            objectName = fileKey;
        }
        while (objectName.startsWith("/") || objectName.startsWith("\\")) {
            objectName = objectName.substring(1);
        }
        return objectName;
    }

    /**
     * 解析 MinIO 访问域名。
     *
     * @return MinIO 访问域名
     */
    private String resolveMinioDomain() {
        return hasText(properties.getMinio().getDomain())
                ? properties.getMinio().getDomain()
                : properties.getMinio().getEndpoint();
    }

    /**
     * 拼接文件访问地址。
     *
     * @param domain 文件访问域名
     * @param bucketName 存储桶名称
     * @param fileKey 文件存储唯一标识
     * @return 文件访问地址
     */
    private String joinUrl(String domain, String bucketName, String fileKey) {
        return domain.replaceAll("/+$", "") + "/" + bucketName + "/" + fileKey.replaceAll("^/+", "");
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
}
