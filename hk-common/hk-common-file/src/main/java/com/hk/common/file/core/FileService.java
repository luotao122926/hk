package com.hk.common.file.core;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.file.FileUtils;
import com.hk.common.file.client.FileStorageClient;
import com.hk.common.file.context.FileStorageContext;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileOperationContext;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileOperationType;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;
import org.springframework.web.multipart.MultipartFile;

import java.util.function.Supplier;

/**
 * 文件公共服务。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public class FileService {
    /**
     * 文件存储上下文缓存。
     */
    private final FileStorageContext storageContext;

    /**
     * 文件存储策略注册器兼容引用。
     */
    private final FileStorageRegistry storageRegistry;

    /**
     * 文件统一执行器。
     */
    private final FileExecutor fileExecutor;

    /**
     * 创建文件公共服务。
     *
     * @param storageContext 文件存储上下文缓存
     * @param fileExecutor 文件统一执行器
     */
    public FileService(FileStorageContext storageContext, FileExecutor fileExecutor) {
        this.storageContext = storageContext;
        this.storageRegistry = null;
        this.fileExecutor = fileExecutor;
    }

    /**
     * 创建文件公共服务。
     *
     * @param storageRegistry 文件存储策略注册器
     * @param fileExecutor 文件统一执行器
     */
    public FileService(FileStorageRegistry storageRegistry, FileExecutor fileExecutor) {
        this.storageContext = null;
        this.storageRegistry = storageRegistry;
        this.fileExecutor = fileExecutor;
    }

    /**
     * 上传表单文件。
     *
     * @param file 表单上传文件对象
     * @return 文件存储结果信息
     */
    public FileInfo upload(MultipartFile file) {
        return upload(file, FileStorageEnum.COMMON);
    }

    /**
     * 按指定文件服务器上传表单文件。
     *
     * @param file 表单上传文件对象
     * @param storageType 文件服务器存储方式
     * @return 文件存储结果信息
     */
    public FileInfo upload(MultipartFile file, FileStorageType storageType) {
        return upload(file, FileStorageEnum.COMMON, storageType);
    }

    /**
     * 上传表单文件。
     *
     * @param file 表单上传文件对象
     * @param fileStorage 文件业务存储目录
     * @return 文件存储结果信息
     */
    public FileInfo upload(MultipartFile file, FileStorageEnum fileStorage) {
        FileUploadRequest request = new FileUploadRequest();
        request.setMultipartFile(file);
        request.setOriginalName(file.getOriginalFilename());
        request.setContentType(file.getContentType());
        request.setFileSize(file.getSize());
        request.setFileStorage(requiredFileStorage(fileStorage));
        return upload(request);
    }

    /**
     * 按指定业务目录和文件服务器上传表单文件。
     *
     * @param file 表单上传文件对象
     * @param fileStorage 文件业务存储目录
     * @param storageType 文件服务器存储方式
     * @return 文件存储结果信息
     */
    public FileInfo upload(MultipartFile file, FileStorageEnum fileStorage, FileStorageType storageType) {
        FileUploadRequest request = new FileUploadRequest();
        request.setMultipartFile(file);
        request.setOriginalName(file.getOriginalFilename());
        request.setContentType(file.getContentType());
        request.setFileSize(file.getSize());
        request.setFileStorage(requiredFileStorage(fileStorage));
        request.setStorageType(storageType);
        return upload(request);
    }

    /**
     * 上传文件。
     *
     * @param request 文件上传请求
     * @return 文件存储结果信息
     */
    public FileInfo upload(FileUploadRequest request) {
        request.setFileStorage(requiredFileStorage(request.getFileStorage()));
        FileOperationContext context = new FileOperationContext();
        context.setBusinessType(request.getBusinessType());
        context.setOperationType(FileOperationType.UPLOAD);
        context.setFileName(request.getOriginalName());
        context.setFileSize(request.getFileSize());
        return fileExecutor.execute(context, () -> {
            try {
                FileInfo fileInfo = resolveClient(request.getStorageType()).upload(request);
                context.setFileKey(fileInfo.getFileKey());
                context.setFileUrl(fileInfo.getUrl());
                return fileInfo;
            } catch (Exception ex) {
                throw new ServiceException(ex.getMessage());
            }
        });
    }

    /**
     * 下载文件。
     *
     * @param fileKey 文件存储唯一标识
     * @return 文件下载结果
     */
    public FileDownloadResult download(String fileKey) {
        return download(fileKey, FileStorageEnum.COMMON);
    }

    /**
     * 按指定文件服务器下载文件。
     *
     * @param fileKey 文件存储唯一标识
     * @param storageType 文件服务器存储方式
     * @return 文件下载结果
     */
    public FileDownloadResult download(String fileKey, FileStorageType storageType) {
        return download(fileKey, FileStorageEnum.COMMON, storageType);
    }

    /**
     * 下载文件。
     *
     * @param fileKey 文件存储唯一标识
     * @param fileStorage 文件业务存储目录
     * @return 文件下载结果
     */
    public FileDownloadResult download(String fileKey, FileStorageEnum fileStorage) {
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(fileKey);
        request.setFileStorage(requiredFileStorage(fileStorage));
        return download(request);
    }

    /**
     * 按指定业务目录和文件服务器下载文件。
     *
     * @param fileKey 文件存储唯一标识
     * @param fileStorage 文件业务存储目录
     * @param storageType 文件服务器存储方式
     * @return 文件下载结果
     */
    public FileDownloadResult download(String fileKey, FileStorageEnum fileStorage, FileStorageType storageType) {
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(fileKey);
        request.setFileStorage(requiredFileStorage(fileStorage));
        request.setStorageType(storageType);
        return download(request);
    }

    /**
     * 下载文件。
     *
     * @param request 文件下载请求
     * @return 文件下载结果
     */
    public FileDownloadResult download(FileDownloadRequest request) {
        request.setFileStorage(requiredFileStorage(request.getFileStorage()));
        FileOperationContext context = new FileOperationContext();
        context.setBusinessType(request.getBusinessType());
        context.setOperationType(FileOperationType.DOWNLOAD);
        context.setFileKey(request.getFileKey());
        context.setFileUrl(request.getFileUrl());
        return fileExecutor.execute(context, () -> {
            try {
                return resolveClient(request.getStorageType()).download(request);
            } catch (Exception ex) {
                throw new ServiceException(ex.getMessage());
            }
        });
    }

    /**
     * 删除文件。
     *
     * @param fileKey 文件存储唯一标识或文件访问地址
     */
    public void delete(String fileKey) {
        delete(fileKey, null);
    }

    /**
     * 按指定文件服务器删除文件。
     *
     * @param fileKey 文件存储唯一标识或文件访问地址
     * @param storageType 文件服务器存储方式
     */
    public void delete(String fileKey, FileStorageType storageType) {
        if (!FileUtils.validateFilePath(fileKey)) {
            throw new ServiceException("文件路径非法，不允许删除: " + fileKey);
        }
        FileOperationContext context = new FileOperationContext();
        context.setOperationType(FileOperationType.DELETE);
        context.setFileKey(fileKey);
        fileExecutor.executeVoid(context, () -> {
            try {
                resolveClient(storageType).delete(fileKey);
            } catch (Exception ex) {
                throw new ServiceException(ex.getMessage());
            }
        });
    }

    /**
     * 执行导入操作并记录文件过程日志。
     *
     * @param context 文件执行上下文
     * @param supplier 导入业务逻辑
     * @param <T> 导入返回结果类型
     * @return 导入返回结果
     */
    public <T> T executeImport(FileOperationContext context, Supplier<T> supplier) {
        context.setOperationType(FileOperationType.IMPORT);
        return fileExecutor.execute(context, supplier);
    }

    /**
     * 执行导出操作并记录文件过程日志。
     *
     * @param context 文件执行上下文
     * @param runnable 导出业务逻辑
     */
    public void executeExport(FileOperationContext context, Runnable runnable) {
        context.setOperationType(FileOperationType.EXPORT);
        fileExecutor.executeVoid(context, runnable);
    }

    /**
     * 获取指定文件服务器对应的存储策略实例。
     *
     * @param storageType 文件服务器存储方式
     * @return 文件存储策略实例
     */
    public AbstractFileStorageStrategy getStorageStrategy(FileStorageType storageType) {
        FileStorageClient storageClient = resolveClient(storageType);
        if (storageClient instanceof AbstractFileStorageStrategy strategy) {
            return strategy;
        }
        throw new ServiceException("文件存储客户端不是兼容策略类型: " + storageClient.getStorageType().getCode());
    }

    /**
     * 获取指定文件服务器对应的存储客户端实例。
     *
     * @param storageType 文件服务器存储方式
     * @return 文件存储客户端实例
     */
    public FileStorageClient getStorageClient(FileStorageType storageType) {
        return resolveClient(storageType);
    }

    /**
     * 根据请求指定的文件服务器解析存储客户端。
     *
     * @param storageType 文件服务器存储方式，为空时使用默认策略
     * @return 文件存储客户端实例
     */
    private FileStorageClient resolveClient(FileStorageType storageType) {
        if (storageContext == null) {
            if (storageRegistry == null) {
                throw new ServiceException("文件存储上下文尚未初始化");
            }
            return storageType == null ? storageRegistry.getCurrentStrategy() : storageRegistry.getStrategy(storageType);
        }
        return storageContext.getClient(storageType);
    }

    /**
     * 验证文件业务存储目录。
     *
     * @param fileStorage 文件业务存储目录
     * @return 文件业务存储目录
     */
    private FileStorageEnum requiredFileStorage(FileStorageEnum fileStorage) {
        if (fileStorage == null) {
            throw new ServiceException("文件业务存储目录不能为空");
        }
        return fileStorage;
    }
}
