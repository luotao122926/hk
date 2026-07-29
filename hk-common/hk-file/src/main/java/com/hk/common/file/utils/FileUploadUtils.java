package com.hk.common.file.utils;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.client.FileStorageClient;
import com.hk.common.file.context.FileStorageContext;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.enums.FileStorageType;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传统一工具类。
 *
 * @author hk
 * @date 2026-07-29 11:20:00
 */
public final class FileUploadUtils {

    /**
     * 文件存储上下文缓存。
     */
    @Setter
    private static volatile FileStorageContext storageContext;

    private FileUploadUtils() {
    }

    /**
     * 获取指定文件服务器对应的存储客户端实例。
     *
     * @param storageType 文件服务器存储方式
     * @return 文件存储客户端实例
     */
    public static FileStorageClient getClient(FileStorageType storageType) {
        return requiredStorageContext().getClient(storageType);
    }

    /**
     * 按请求中的文件服务器上传文件。
     *
     * @param request 文件上传请求
     * @return 文件存储结果信息
     */
    public static FileInfo upload(FileUploadRequest request) {
        try {
            return getClient(request.getStorageType()).upload(request);
        } catch (Exception ex) {
            throw new ServiceException(ex.getMessage());
        }
    }

    /**
     * 按请求中的文件服务器下载文件。
     *
     * @param request 文件下载请求
     * @return 文件下载结果
     */
    public static FileDownloadResult download(FileDownloadRequest request) {
        try {
            return getClient(request.getStorageType()).download(request);
        } catch (Exception ex) {
            throw new ServiceException(ex.getMessage());
        }
    }

    /**
     * 按指定文件服务器删除文件。
     *
     * @param fileKey 文件存储唯一标识或文件访问地址
     * @param storageType 文件服务器存储方式
     */
    public static void delete(String fileKey, FileStorageType storageType) {
        try {
            getClient(storageType).delete(fileKey);
        } catch (Exception ex) {
            throw new ServiceException(ex.getMessage());
        }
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
     * @param file 表单上传文件对象
     * @param storageType 文件服务器存储方式
     * @return 文件上传请求
     */
    public static FileUploadRequest buildUploadRequest(MultipartFile file, FileStorageType storageType) {
        return buildUploadRequest(file, FileStorageEnum.COMMON, storageType);
    }

    /**
     * 构建指定业务目录和文件服务器的文件上传请求。
     *
     * @param file 表单上传文件对象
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
        request.setFileStorage(fileStorage == null ? FileStorageEnum.COMMON : fileStorage);
        request.setStorageType(storageType);
        return request;
    }

    /**
     * 构建指定文件服务器的文件下载请求。
     *
     * @param fileKey 文件存储唯一标识
     * @param storageType 文件服务器存储方式
     * @return 文件下载请求
     */
    public static FileDownloadRequest buildDownloadRequest(String fileKey, FileStorageType storageType) {
        return buildDownloadRequest(fileKey, FileStorageEnum.COMMON, storageType);
    }

    /**
     * 构建指定业务目录和文件服务器的文件下载请求。
     *
     * @param fileKey 文件存储唯一标识
     * @param fileStorage 文件业务存储目录
     * @param storageType 文件服务器存储方式
     * @return 文件下载请求
     */
    public static FileDownloadRequest buildDownloadRequest(String fileKey,
                                                           FileStorageEnum fileStorage,
                                                           FileStorageType storageType) {
        FileDownloadRequest request = new FileDownloadRequest();
        request.setFileKey(fileKey);
        request.setFileStorage(fileStorage == null ? FileStorageEnum.COMMON : fileStorage);
        request.setStorageType(storageType);
        return request;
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
}
