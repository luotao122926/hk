package com.hk.common.file.config;

import com.hk.common.file.core.FileExecutor;
import com.hk.common.file.core.FileService;
import com.hk.common.file.core.FileStorageRegistry;
import com.hk.common.file.log.FileOperationLogService;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 公共文件组件自动配置。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@AutoConfiguration
@EnableConfigurationProperties(FileProperties.class)
@ComponentScan(basePackages = "com.hk.common.file")
public class FileAutoConfiguration {
    /**
     * 创建文件存储策略注册器。
     *
     * @param strategies 文件存储策略列表
     * @param properties 文件组件配置
     * @return 文件存储策略注册器
     */
    @Bean
    @ConditionalOnMissingBean
    public FileStorageRegistry fileStorageRegistry(List<AbstractFileStorageStrategy> strategies,
                                                   FileProperties properties) {
        return new FileStorageRegistry(strategies, properties);
    }

    /**
     * 创建文件执行器。
     *
     * @param properties 文件组件配置
     * @param logService 文件操作日志服务
     * @return 文件执行器
     */
    @Bean
    @ConditionalOnMissingBean
    public FileExecutor fileExecutor(FileProperties properties, FileOperationLogService logService) {
        return new FileExecutor(properties, logService);
    }

    /**
     * 创建文件公共服务。
     *
     * @param storageRegistry 文件存储策略注册器
     * @param fileExecutor 文件执行器
     * @return 文件公共服务
     */
    @Bean
    @ConditionalOnMissingBean
    public FileService fileService(FileStorageRegistry storageRegistry, FileExecutor fileExecutor) {
        return new FileService(storageRegistry, fileExecutor);
    }

    /**
     * 创建 MinIO 客户端。
     *
     * @param properties 文件组件配置
     * @return MinIO 客户端
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "hk.file", name = "storage-type", havingValue = "minio")
    public MinioClient minioClient(FileProperties properties) {
        FileProperties.Minio minio = properties.getMinio();
        if (!StringUtils.hasText(minio.getEndpoint())) {
            throw new IllegalArgumentException("MinIO 文件存储缺少 endpoint 配置");
        }
        return MinioClient.builder()
                .endpoint(minio.getEndpoint())
                .credentials(minio.getAccessKey(), minio.getSecretKey())
                .build();
    }
}
