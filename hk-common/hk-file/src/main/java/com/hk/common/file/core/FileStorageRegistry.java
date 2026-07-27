package com.hk.common.file.core;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件存储策略注册器。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileStorageRegistry {
    /**
     * 文件存储策略映射。
     */
    private final Map<String, AbstractFileStorageStrategy> strategyMap = new LinkedHashMap<>();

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
    public FileStorageRegistry(List<AbstractFileStorageStrategy> strategies, FileProperties properties) {
        this.properties = properties;
        for (AbstractFileStorageStrategy strategy : strategies) {
            String storageType = strategy.getStorageType();
            if (StringUtils.isEmpty(storageType)) {
                throw new ServiceException("存在未配置存储类型的文件策略");
            }
            if (strategyMap.putIfAbsent(storageType.toLowerCase(), strategy) != null) {
                throw new ServiceException("文件存储策略重复注册: " + storageType);
            }
        }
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
     * 根据存储类型获取文件存储策略。
     *
     * @param storageType 文件存储类型
     * @return 文件存储策略
     */
    public AbstractFileStorageStrategy getStrategy(String storageType) {
        if (StringUtils.isEmpty(storageType)) {
            throw new ServiceException("文件存储类型不能为空");
        }
        AbstractFileStorageStrategy strategy = strategyMap.get(storageType.toLowerCase());
        if (strategy == null) {
            throw new ServiceException("未找到文件存储策略: " + storageType);
        }
        return strategy;
    }
}
