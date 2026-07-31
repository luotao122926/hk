package com.hk.common.file.config;

import com.hk.common.file.core.FileExecutor;
import com.hk.common.file.core.FileService;
import com.hk.common.file.core.FileStorageRegistry;
import com.hk.common.file.context.FileStorageContext;
import com.hk.common.file.log.FileOperationLogService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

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
     * @param storageContext 文件存储上下文缓存
     * @param properties 文件组件配置
     * @return 文件存储策略注册器
     */
    @Bean
    @ConditionalOnMissingBean
    public FileStorageRegistry fileStorageRegistry(FileStorageContext storageContext,
                                                   FileProperties properties) {
        return new FileStorageRegistry(storageContext, properties);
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
     * @param storageContext 文件存储上下文缓存
     * @param fileExecutor 文件执行器
     * @return 文件公共服务
     */
    @Bean
    @ConditionalOnMissingBean
    public FileService fileService(FileStorageContext storageContext, FileExecutor fileExecutor) {
        return new FileService(storageContext, fileExecutor);
    }

}
