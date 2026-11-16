package com.hk.common.file.utils;

import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileOperationContext;
import com.hk.common.file.domain.FileUploadRequest;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.file.FileUtils;
import com.hk.common.file.client.FileStorageClient;
import com.hk.common.file.config.FileProperties;
import com.hk.common.file.context.FileStorageContext;
import com.hk.common.file.domain.*;
import com.hk.common.file.enums.FileOperationStatus;
import com.hk.common.file.enums.FileOperationType;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.log.domain.FileOperationLog;
import com.hk.common.file.log.service.FileOperationLogService;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.function.Supplier;

/**
 * 文件操作统一门面，集中提供上传、下载、删除及文件过程日志能力。
 *
 * @author hk
 * @date 2026-07-31 10:15:00
 */
public final class FileUploadUtils {

    /**
     * 文件存储上下文缓存。
     */
    private static volatile FileStorageContext storageContext;

    /**
     * 公共文件组件配置属性。
     */
    private static volatile FileProperties properties;

    /**
     * 文件操作日志服务。
     */
    private static volatile FileOperationLogService logService;

    /**
     * 禁止创建文件操作工具实例。
     */
    private FileUploadUtils() {
    }

    /**
     * 初始化文件操作统一门面。
     *
     * @param fileStorageContext  文件存储上下文缓存
     * @param fileProperties      公共文件组件配置属性
     * @param operationLogService 文件操作日志服务
     */
    public static void initialize(FileStorageContext fileStorageContext,
                                  FileProperties fileProperties,
                                  FileOperationLogService operationLogService) {
        properties = fileProperties;
        logService = operationLogService;
        storageContext = fileStorageContext;
    }

    /**
     * 上传表单文件到默认业务目录和默认文件服务器。
     *
     * @param file 表单上传文件对象
     * @return 文件存储结果信息
     */
    public static FileInfo upload(MultipartFile file) {
        return upload(buildUploadRequest(file));
    }

    /**
     * 上传表单文件到默认业务目录和指定文件服务器。
     *
     * @param file        表单上传文件对象
     * @param storageType 文件服务器存储方式
     * @return 文件存储结果信息
     */
    public static FileInfo upload(MultipartFile file, FileStorageType storageType) {
        return upload(buildUploadRequest(file, storageType));
    }

    /**
     * 上传表单文件到指定业务目录和默认文件服务器。
     *
     * @param file        表单上传文件对象
     * @param fileStorage 文件业务存储目录
     * @return 文件存储结果信息
     */
    public static FileInfo upload(MultipartFile file, FileStorageEnum fileStorage) {
        return upload(buildUploadRequest(file, fileStorage, null));
    }

    /**
     * 上传表单文件到指定业务目录和指定文件服务器。
     *
     * @param file        表单上传文件对象
     * @param fileStorage 文件业务存储目录
     * @param storageType 文件服务器存储方式
     * @return 文件存储结果信息
     */
    public static FileInfo upload(MultipartFile file,
                                  FileStorageEnum fileStorage,
                                  FileStorageType storageType) {
        return upload(buildUploadRequest(file, fileStorage, storageType));
    }

    /**
     * 按请求参数上传文件并记录操作日志。
     *
     * @param request 文件上传请求
     * @return 文件存储结果信息
     */
    public static FileInfo upload(FileUploadRequest request) {
        request.setFileStorage(requiredFileStorage(request.getFileStorage()));
        FileOperationContext context = new FileOperationContext();
        context.setBusinessType(request.getBusinessType());
        context.setOperationType(FileOperationType.UPLOAD);
        context.setFileName(request.getOriginalName());
        context.setFileSize(request.getFileSize());
        context.setTotalCount(1);
        return execute(context, () -> {
            try {
                FileInfo fileInfo = resolveClient(request.getStorageType()).upload(request);
                context.setFileKey(fileInfo.getFileKey());
                context.setFileUrl(fileInfo.getUrl());
                context.setSuccessCount(1);
                context.setErrorCount(0);
                return fileInfo;
            } catch (Exception exception) {
                context.setSuccessCount(0);
                context.setErrorCount(1);
                throw asServiceException(exception);
            }
        });
    }

    /**
     * 批量上传文件并统一转发到对应存储客户端。
     *
     * @param request 批量文件上传请求
     * @return 文件存储结果集合
     */
    public static List<FileInfo> uploadBatch(FileUploadRequest request) {
        request.setFileStorage(requiredFileStorage(request.getFileStorage()));
        FileOperationContext context = new FileOperationContext();
        context.setBusinessType(request.getBusinessType());
        context.setOperationType(FileOperationType.UPLOAD);
        int totalCount = request.getMultipartFiles() == null ? 0 : request.getMultipartFiles().size();
        context.setTotalCount(totalCount);
        return execute(context, () -> {
            try {
                List<FileInfo> result = resolveClient(request.getStorageType()).uploadBatch(request);
                int successCount = result == null ? 0 : result.size();
                context.setSuccessCount(successCount);
                context.setErrorCount(Math.max(totalCount - successCount, 0));
                return result;
            } catch (Exception exception) {
                context.setSuccessCount(0);
                context.setErrorCount(totalCount);
                throw asServiceException(exception);
            }
        });
    }

    /**
     * 从默认业务目录和默认文件服务器下载文件。
     *
     * @param fileKey 文件存储唯一标识
     * @return 文件下载结果
     */
    public static FileDownloadResult download(String fileKey) {
        return download(fileKey, FileStorageEnum.COMMON);
    }

    /**
     * 从默认业务目录和指定文件服务器下载文件。
     *
     * @param fileKey     文件存储唯一标识
     * @param storageType 文件服务器存储方式
     * @return 文件下载结果
     */
    public static FileDownloadResult download(String fileKey, FileStorageType storageType) {
        return download(fileKey, FileStorageEnum.COMMON, storageType);
    }

    /**
     * 从指定业务目录和默认文件服务器下载文件。
     *
     * @param fileKey     文件存储唯一标识
     * @param fileStorage 文件业务存储目录
     * @return 文件下载结果
     */
    public static FileDownloadResult download(String fileKey, FileStorageEnum fileStorage) {
        return download(buildDownloadRequest(fileKey, fileStorage, null));
    }

    /**
     * 从指定业务目录和指定文件服务器下载文件。
     *
     * @param fileKey     文件存储唯一标识
     * @param fileStorage 文件业务存储目录
     * @param storageType 文件服务器存储方式
     * @return 文件下载结果
     */
    public static FileDownloadResult download(String fileKey,
                                              FileStorageEnum fileStorage,
                                              FileStorageType storageType) {
        return download(buildDownloadRequest(fileKey, fileStorage, storageType));
    }

    /**
     * 按请求参数下载文件并记录操作日志。
     *
     * @param request 文件下载请求
     * @return 文件下载结果
     */
    public static FileDownloadResult download(FileDownloadRequest request) {
        request.setFileStorage(requiredFileStorage(request.getFileStorage()));
        FileOperationContext context = new FileOperationContext();
        context.setBusinessType(request.getBusinessType());
        context.setOperationType(FileOperationType.DOWNLOAD);
        context.setFileKey(request.getFileKey());
        context.setFileUrl(request.getFileUrl());
        context.setTotalCount(1);
        return execute(context, () -> {
            try {
                FileDownloadResult result = resolveClient(request.getStorageType()).download(request);
                context.setFileName(result.getFileName());
                context.setFileSize(result.getFileSize());
                context.setSuccessCount(1);
                context.setErrorCount(0);
                return result;
            } catch (Exception exception) {
                context.setSuccessCount(0);
                context.setErrorCount(1);
                throw asServiceException(exception);
            }
        });
    }

    /**
     * 从默认文件服务器删除文件。
     *
     * @param fileKey 文件存储唯一标识或文件访问地址
     */
    public static void delete(String fileKey) {
        delete(fileKey, null);
    }

    /**
     * 从指定文件服务器删除文件并记录操作日志。
     *
     * @param fileKey     文件存储唯一标识或文件访问地址
     * @param storageType 文件服务器存储方式
     */
    public static void delete(String fileKey, FileStorageType storageType) {
        if (!FileUtils.validateFilePath(fileKey)) {
            throw new ServiceException("文件路径非法，不允许删除: " + fileKey);
        }
        FileOperationContext context = new FileOperationContext();
        context.setOperationType(FileOperationType.DELETE);
        context.setFileKey(fileKey);
        executeVoid(context, () -> {
            try {
                resolveClient(storageType).delete(fileKey);
            } catch (Exception exception) {
                throw asServiceException(exception);
            }
        });
    }

    /**
     * 执行导入操作并记录文件过程日志。
     *
     * @param context  文件执行上下文
     * @param supplier 导入业务逻辑
     * @param <T>      导入返回结果类型
     * @return 导入返回结果
     */
    public static <T> T executeImport(FileOperationContext context, Supplier<T> supplier) {
        context.setOperationType(FileOperationType.IMPORT);
        return execute(context, supplier);
    }

    /**
     * 执行导出操作并记录文件过程日志。
     *
     * @param context  文件执行上下文
     * @param runnable 导出业务逻辑
     */
    public static void executeExport(FileOperationContext context, Runnable runnable) {
        context.setOperationType(FileOperationType.EXPORT);
        executeVoid(context, runnable);
    }

    /**
     * 构建默认业务目录的文件上传请求。
     *
     * @param file 表单上传文件对象
     * @return 文件上传请求
     */
    public static FileUploadRequest buildUploadRequest(MultipartFile file) {
        return buildUploadRequest(file, FileStorageEnum.COMMON, null);
    }

    /**
     * 构建指定文件服务器的文件上传请求。
     *
     * @param file        表单上传文件对象
     * @param storageType 文件服务器存储方式
     * @return 文件上传请求
     */
    public static FileUploadRequest buildUploadRequest(MultipartFile file, FileStorageType storageType) {
        return buildUploadRequest(file, FileStorageEnum.COMMON, storageType);
    }

    /**
     * 构建指定业务目录和文件服务器的文件上传请求。
     *
     * @param file        表单上传文件对象
     * @param fileStorage 文件业务存储目录
     * @param storageType 文件服务器存储方式
     * @return 文件上传请求
     */
    public static FileUploadRequest buildUploadRequest(MultipartFile file,
                                                       FileStorageEnum fileStorage,
                                                       FileStorageType storageType) {
        FileUploadRequest request = new FileUploadRequest();
        request.setMultipartFile(file);
        request.setOriginalName(file.getOriginalFilename());
        request.setContentType(file.getContentType());
        request.setFileSize(file.getSize());
        request.setFileStorage(requiredFileStorage(fileStorage));
        request.setStorageType(storageType);
        return request;
    }

    /**
     * 构建指定文件服务器的文件下载请求。
     *
     * @param fileKey     文件存储唯一标识
     * @param storageType 文件服务器存储方式
     * @return 文件下载请求
     */
    public static FileDownloadRequest buildDownloadRequest(String fileKey, FileStorageType storageType) {
        return buildDownloadRequest(fileKey, FileStorageEnum.COMMON, storageType);
    }

    /**
     * 构建指定业务目录和文件服务器的文件下载请求。
     *
     * @param fileKey     文件存储唯一标识
     * @param fileStorage 文件业务存储目录
     * @param storageType 文件服务器存储方式
     * @return 文件下载请求
     */
    public static FileDownloadRequest buildDownloadRequest(String fileKey,
                                                           FileStorageEnum fileStorage,
                                                           FileStorageType storageType) {
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(fileKey);
        request.setFileStorage(requiredFileStorage(fileStorage));
        request.setStorageType(storageType);
        return request;
    }

    /**
     * 执行有返回值的文件操作并统一记录执行结果。
     *
     * @param context  文件执行上下文
     * @param supplier 文件操作逻辑
     * @param <T>      返回结果类型
     * @return 文件操作返回结果
     */
    private static <T> T execute(FileOperationContext context, Supplier<T> supplier) {
        long beginTime = System.currentTimeMillis();
        try {
            T result = supplier.get();
            saveLog(context, FileOperationStatus.SUCCESS, System.currentTimeMillis() - beginTime, null);
            return result;
        } catch (RuntimeException exception) {
            saveLog(context, FileOperationStatus.FAILURE,
                    System.currentTimeMillis() - beginTime, exception.getMessage());
            throw exception;
        }
    }

    /**
     * 执行无返回值的文件操作并统一记录执行结果。
     *
     * @param context  文件执行上下文
     * @param runnable 文件操作逻辑
     */
    private static void executeVoid(FileOperationContext context, Runnable runnable) {
        execute(context, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * 保存文件操作日志。
     *
     * @param context      文件执行上下文
     * @param status       文件操作状态
     * @param costTime     执行耗时毫秒数
     * @param errorMessage 错误消息
     */
    private static void saveLog(FileOperationContext context,
                                FileOperationStatus status,
                                long costTime,
                                String errorMessage) {
        FileProperties fileProperties = requiredProperties();
        if (!fileProperties.isEnableLog() || context == null) {
            return;
        }
        FileOperationLog operationLog = new FileOperationLog();
        operationLog.setBusinessType(context.getBusinessType());
        operationLog.setOperationType(context.getOperationType());
        operationLog.setStatus(status == null ? null : status.getCode());
        operationLog.setStorageType(fileProperties.getStorageType());
        operationLog.setDownloadType(fileProperties.getDownloadType());
        operationLog.setFileName(context.getFileName());
        operationLog.setFileKey(context.getFileKey());
        operationLog.setFileUrl(context.getFileUrl());
        operationLog.setFileSize(context.getFileSize());
        operationLog.setTotalCount(context.getTotalCount());
        operationLog.setSuccessCount(context.getSuccessCount());
        operationLog.setErrorCount(context.getErrorCount());
        operationLog.setCostTime(costTime);
        operationLog.setErrorMessage(errorMessage);
        requiredLogService().save(operationLog);
    }

    /**
     * 将文件客户端异常转换为公共业务异常。
     *
     * @param exception 文件客户端异常
     * @return 公共业务异常
     */
    private static ServiceException asServiceException(Exception exception) {
        if (exception instanceof ServiceException serviceException) {
            return serviceException;
        }
        return new ServiceException(exception.getMessage());
    }

    /**
     * 验证文件业务存储目录。
     *
     * @param fileStorage 文件业务存储目录
     * @return 文件业务存储目录
     */
    private static FileStorageEnum requiredFileStorage(FileStorageEnum fileStorage) {
        if (fileStorage == null) {
            throw new ServiceException("文件业务存储目录不能为空");
        }
        return fileStorage;
    }

    /**
     * 获取指定文件服务器对应的内部存储客户端。
     *
     * @param storageType 文件服务器存储方式
     * @return 文件存储客户端实例
     */
    private static FileStorageClient resolveClient(FileStorageType storageType) {
        return requiredStorageContext().getClient(storageType);
    }

    /**
     * 获取已初始化的文件存储上下文。
     *
     * @return 文件存储上下文缓存
     */
    private static FileStorageContext requiredStorageContext() {
        if (storageContext == null) {
            throw new ServiceException("文件存储上下文尚未初始化");
        }
        return storageContext;
    }

    /**
     * 获取已初始化的文件组件配置。
     *
     * @return 文件组件配置
     */
    private static FileProperties requiredProperties() {
        if (properties == null) {
            throw new ServiceException("文件组件配置尚未初始化");
        }
        return properties;
    }

    /**
     * 获取已初始化的文件操作日志服务。
     *
     * @return 文件操作日志服务
     */
    private static FileOperationLogService requiredLogService() {
        if (logService == null) {
            throw new ServiceException("文件操作日志服务尚未初始化");
        }
        return logService;
    }
}
