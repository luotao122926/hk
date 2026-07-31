package com.hk.common.file.strategy.minio;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.springframework.beans.factory.ObjectProvider;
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
     * 懒加载创建的 MinIO 客户端。
     */
    private volatile MinioClient lazyMinioClient;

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
    public FileStorageType getStorageType() {
        return FileStorageType.MINIO;
    }

    @Override
    public FileInfo upload(FileUploadRequest request) throws Exception {
        MultipartFile file = validateUploadRequest(request);
        String fileKey = buildFileKey(request, file);
        try (InputStream inputStream = file.getInputStream()) {
            getClient().putObject(PutObjectArgs.builder()
                    .bucket(properties.getMinio().getBucketName())
                    .object(fileKey)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        }
        return buildFileInfo(fileKey, file, joinUrl(resolveMinioDomain(), properties.getMinio().getBucketName(), fileKey));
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
        if (client != null) {
            return client;
        }
        if (lazyMinioClient == null) {
            synchronized (this) {
                if (lazyMinioClient == null) {
                    validateMinioProperties();
                    FileProperties.Minio minio = properties.getMinio();
                    lazyMinioClient = MinioClient.builder()
                            .endpoint(minio.getEndpoint())
                            .credentials(minio.getAccessKey(), minio.getSecretKey())
                            .build();
                }
            }
        }
        return lazyMinioClient;
    }

    /**
     * 校验 MinIO 存储配置。
     */
    private void validateMinioProperties() {
        FileProperties.Minio minio = properties.getMinio();
        if (minio == null) {
            throw new ServiceException("MinIO 文件存储配置不能为空");
        }
        if (!hasText(minio.getEndpoint())) {
            throw new ServiceException("MinIO 文件存储缺少 endpoint 配置");
        }
        if (!hasText(minio.getAccessKey())) {
            throw new ServiceException("MinIO 文件存储缺少 accessKey 配置");
        }
        if (!hasText(minio.getSecretKey())) {
            throw new ServiceException("MinIO 文件存储缺少 secretKey 配置");
        }
        if (!hasText(minio.getBucketName())) {
            throw new ServiceException("MinIO 文件存储缺少 bucketName 配置");
        }
    }

    /**
     * 解析 MinIO 对象名称。
     *
     * @param request 文件下载请求
     * @return MinIO 对象名称
     */
    private String resolveObjectName(FileDownloadRequest request) {
        String fileKey = validateDownloadRequest(request);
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
        return normalizeFileKey(objectName, request.getFileStorage());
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
    protected String joinUrl(String domain, String bucketName, String fileKey) {
        return domain.replaceAll("/+$", "") + "/" + bucketName + "/" + fileKey.replaceAll("^/+", "");
    }
}
