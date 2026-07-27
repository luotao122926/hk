package com.hk.common.file.log;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
     * 保存文件操作日志。
     *
     * @param operationLog 文件操作日志对象
     */
    public void save(FileOperationLog operationLog) {
        if (operationLog == null) {
            return;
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
