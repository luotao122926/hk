package com.hk.common.file.log;

import com.hk.common.file.mapper.FileOperationLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/**
 * 文件操作日志服务。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Service
public class FileOperationLogService {
    /**
     * 文件操作日志记录器。
     */
    private static final Logger log = LoggerFactory.getLogger(FileOperationLogService.class);

    /**
     * 文件操作日志 Mapper 提供器。
     */
    private final ObjectProvider<FileOperationLogMapper> logMapperProvider;

    /**
     * 创建文件操作日志服务。
     *
     * @param logMapperProvider 文件操作日志 Mapper 提供器
     */
    public FileOperationLogService(ObjectProvider<FileOperationLogMapper> logMapperProvider) {
        this.logMapperProvider = logMapperProvider;
    }

    /**
     * 保存文件操作日志。
     *
     * @param operationLog 文件操作日志对象
     */
    public void save(FileOperationLog operationLog) {
        if (operationLog == null) {
            return;
        }
        FileOperationLogMapper logMapper = logMapperProvider.getIfAvailable();
        if (logMapper != null) {
            try {
                logMapper.insert(operationLog);
                return;
            } catch (Exception ex) {
                log.warn("文件操作日志写入数据库失败，已降级为普通日志记录: {}", ex.getMessage());
            }
        }
        log.info("文件操作日志 businessType={}, operationType={}, status={}, storageType={}, fileKey={}, costTime={}",
                operationLog.getBusinessType(),
                operationLog.getOperationType(),
                operationLog.getStatus(),
                operationLog.getStorageType(),
                operationLog.getFileKey(),
                operationLog.getCostTime());
    }
}
