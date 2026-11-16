package com.hk.common.file.client;

import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageType;

import java.util.List;

/**
 * 文件存储客户端公共接口。
 *
 * @author hk
 * @date 2026-07-29 10:05:00
 */
public interface FileStorageClient {

    /**
     * 获取当前文件存储客户端对应的存储类型。
     *
     * @return 文件存储类型
     */
    FileStorageType getStorageType();

    /**
     * 上传文件并返回文件存储结果。
     *
     * @param request 文件上传请求
     * @return 文件存储结果信息
     * @throws Exception 文件上传失败时抛出
     */
    FileInfo upload(FileUploadRequest request) throws Exception;

    /**
     * 批量上传文件。
     *
     * @param request 批量文件上传请求
     * @return 文件存储结果集合
     * @throws Exception 批量上传失败时抛出
     */
    default List<FileInfo> uploadBatch(FileUploadRequest request) throws Exception {
        throw new UnsupportedOperationException("当前文件存储客户端不支持批量上传");
    }

    /**
     * 下载文件并返回文件下载结果。
     *
     * @param request 文件下载请求
     * @return 文件下载结果
     * @throws Exception 文件下载失败时抛出
     */
    FileDownloadResult download(FileDownloadRequest request) throws Exception;

    /**
     * 删除指定文件。
     *
     * @param fileKey 文件存储唯一标识或文件访问地址
     * @throws Exception 文件删除失败时抛出
     */
    void delete(String fileKey) throws Exception;
}
