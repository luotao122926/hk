package com.hk.common.file.core;

import com.hk.common.file.config.FileProperties;
import com.hk.common.file.domain.FileOperationContext;
import com.hk.common.file.enums.FileOperationStatus;
import com.hk.common.file.log.FileOperationLog;
import com.hk.common.file.log.FileOperationLogService;

import java.util.function.Supplier;

/**
 * 文件统一执行器。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileExecutor {
    /**
     * 公共文件组件配置属性。
     */
    private final FileProperties properties;

    /**
     * 文件操作日志服务。
     */
    private final FileOperationLogService logService;

    /**
     * 创建文件统一执行器。
     *
     * @param properties 公共文件组件配置属性
     * @param logService 文件操作日志服务
     */
    public FileExecutor(FileProperties properties, FileOperationLogService logService) {
        this.properties = properties;
        this.logService = logService;
    }

    /**
     * 执行有返回值的文件操作。
     *
     * @param context 文件执行上下文
     * @param supplier 文件操作逻辑
     * @param <T> 返回结果类型
     * @return 文件操作返回结果
     */
    public <T> T execute(FileOperationContext context, Supplier<T> supplier) {
        long beginTime = System.currentTimeMillis();
        try {
            T result = supplier.get();
            saveLog(context, FileOperationStatus.SUCCESS, System.currentTimeMillis() - beginTime, null);
            return result;
        } catch (RuntimeException ex) {
            saveLog(context, FileOperationStatus.FAILURE, System.currentTimeMillis() - beginTime, ex.getMessage());
            throw ex;
        }
    }

    /**
     * 执行无返回值的文件操作。
     *
     * @param context 文件执行上下文
     * @param runnable 文件操作逻辑
     */
    public void executeVoid(FileOperationContext context, Runnable runnable) {
        execute(context, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * 保存文件操作日志。
     *
     * @param context 文件执行上下文
     * @param status 文件操作状态
     * @param costTime 执行耗时毫秒数
     * @param errorMessage 错误消息
     */
    private void saveLog(FileOperationContext context, FileOperationStatus status, long costTime, String errorMessage) {
        if (!properties.isEnableLog() || context == null) {
            return;
        }
        FileOperationLog operationLog = new FileOperationLog();
        operationLog.setBusinessType(context.getBusinessType());
        operationLog.setOperationType(context.getOperationType());
        operationLog.setStatus(status);
        operationLog.setStorageType(properties.getStorageType());
        operationLog.setDownloadType(properties.getDownloadType());
        operationLog.setFileName(context.getFileName());
        operationLog.setFileKey(context.getFileKey());
        operationLog.setFileUrl(context.getFileUrl());
        operationLog.setFileSize(context.getFileSize());
        operationLog.setTotalCount(context.getTotalCount());
        operationLog.setSuccessCount(context.getSuccessCount());
        operationLog.setErrorCount(context.getErrorCount());
        operationLog.setOperName(context.getOperName());
        operationLog.setCostTime(costTime);
        operationLog.setErrorMessage(errorMessage);
        logService.save(operationLog);
    }
}
