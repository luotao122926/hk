package com.hk.common.file.context;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.file.client.FileStorageClient;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.log.service.FileOperationLogService;
import com.hk.common.file.utils.FileUploadUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 文件存储上下文缓存。
 *
 * @author hk
 * @date 2026-07-31 10:15:00
 */
@Component
public class FileStorageContext {
    /**
     * 文件存储客户端缓存。
     */
    private final Map<FileStorageType, FileStorageClient> storageClientMap = new EnumMap<>(FileStorageType.class);

    /**
     * 公共文件组件配置属性。
     */
    private final FileProperties properties;

    /**
     * 创建文件存储上下文缓存。
     *
     * @param storageClients 文件存储客户端列表
     * @param properties     公共文件组件配置属性
     * @param logService     文件操作日志服务
     */
    public FileStorageContext(List<FileStorageClient> storageClients,
                              FileProperties properties,
                              FileOperationLogService logService) {
        this.properties = properties;
        for (FileStorageClient storageClient : storageClients) {
            FileStorageType storageType = storageClient.getStorageType();
            if (storageType == null) {
                throw new ServiceException("存在未配置存储类型的文件存储客户端");
            }
            if (storageClientMap.putIfAbsent(storageType, storageClient) != null) {
                throw new ServiceException("文件存储客户端重复注册: " + storageType.getCode());
            }
        }
        FileUploadUtils.initialize(this, properties, logService);
    }

    /**
     * 获取当前默认文件存储客户端。
     *
     * @return 文件存储客户端
     */
    public FileStorageClient getCurrentClient() {
        return getClient(properties.getStorageType());
    }

    /**
     * 根据文件服务器存储方式获取文件存储客户端。
     *
     * @param storageType 文件服务器存储方式
     * @return 文件存储客户端
     */
    public FileStorageClient getClient(FileStorageType storageType) {
        if (storageType == null) {
            return getCurrentClient();
        }
        FileStorageClient storageClient = storageClientMap.get(storageType);
        if (storageClient == null) {
            throw new ServiceException("未找到文件存储客户端: " + storageType.getCode());
        }
        return storageClient;
    }

    /**
     * 根据文件存储类型编码获取文件存储客户端。
     *
     * @param storageType 文件存储类型编码
     * @return 文件存储客户端
     */
    public FileStorageClient getClient(String storageType) {
        if (StringUtils.isEmpty(storageType)) {
            throw new ServiceException("文件存储类型不能为空");
        }
        for (FileStorageType value : FileStorageType.values()) {
            if (value.getCode().equalsIgnoreCase(storageType)) {
                return getClient(value);
            }
        }
        throw new ServiceException("文件存储类型不支持: " + storageType);
    }

    /**
     * 获取文件存储客户端不可变缓存。
     *
     * @return 文件存储客户端不可变缓存
     */
    public Map<FileStorageType, FileStorageClient> getStorageClientMap() {
        return Collections.unmodifiableMap(storageClientMap);
    }
}
