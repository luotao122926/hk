package com.hk.common.file.strategy;

import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;

/**
 * 文件存储策略抽象类。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public abstract class AbstractFileStorageStrategy {
    /**
     * 获取文件存储策略类型。
     *
     * @return 文件存储策略类型
     */
    public abstract String getStorageType();

    /**
     * 上传文件。
     *
     * @param request 文件上传请求
     * @return 文件存储结果信息
     * @throws Exception 文件上传失败时抛出
     */
    public abstract FileInfo upload(FileUploadRequest request) throws Exception;

    /**
     * 下载文件。
     *
     * @param request 文件下载请求
     * @return 文件下载结果
     * @throws Exception 文件下载失败时抛出
     */
    public abstract FileDownloadResult download(FileDownloadRequest request) throws Exception;

    /**
     * 删除文件。
     *
     * @param fileKey 文件存储唯一标识
     * @throws Exception 文件删除失败时抛出
     */
    public abstract void delete(String fileKey) throws Exception;
}
