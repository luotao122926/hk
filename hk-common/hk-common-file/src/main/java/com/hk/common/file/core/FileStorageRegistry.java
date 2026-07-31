package com.hk.common.file.core;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.client.FileStorageClient;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.context.FileStorageContext;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;

import java.util.List;

/**
 * 文件存储策略注册器。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileStorageRegistry {
    /**
     * 文件存储上下文缓存。
     */
    private final FileStorageContext storageContext;

    /**
     * 公共文件组件配置属性。
     */
    private final FileProperties properties;

    /**
     * 创建文件存储策略注册器。
     *
     * @param strategies 文件存储策略列表
     * @param properties 公共文件组件配置属性
     */
    public FileStorageRegistry(List<FileStorageClient> strategies, FileProperties properties) {
        this.properties = properties;
        this.storageContext = new FileStorageContext(strategies, properties);
    }

    /**
     * 创建文件存储策略注册器。
     *
     * @param storageContext 文件存储上下文缓存
     * @param properties 公共文件组件配置属性
     */
    public FileStorageRegistry(FileStorageContext storageContext, FileProperties properties) {
        this.properties = properties;
        this.storageContext = storageContext;
    }

    /**
     * 根据当前配置获取文件存储策略。
     *
     * @return 文件存储策略
     */
    public AbstractFileStorageStrategy getCurrentStrategy() {
        return getStrategy(properties.getStorageType());
    }

    /**
     * 根据文件服务器存储方式获取文件存储策略。
     *
     * @param storageType 文件服务器存储方式
     * @return 文件存储策略
     */
    public AbstractFileStorageStrategy getStrategy(FileStorageType storageType) {
        return asStrategy(storageContext.getClient(storageType));
    }

    /**
     * 根据存储类型获取文件存储策略。
     *
     * @param storageType 文件存储类型
     * @return 文件存储策略
     */
    public AbstractFileStorageStrategy getStrategy(String storageType) {
        return asStrategy(storageContext.getClient(storageType));
    }

    /**
     * 将文件存储客户端转换为兼容策略类型。
     *
     * @param storageClient 文件存储客户端
     * @return 文件存储策略
     */
    private AbstractFileStorageStrategy asStrategy(FileStorageClient storageClient) {
        if (storageClient instanceof AbstractFileStorageStrategy strategy) {
            return strategy;
        }
        throw new ServiceException("文件存储客户端不是兼容策略类型: " + storageClient.getStorageType().getCode());
    }
}
