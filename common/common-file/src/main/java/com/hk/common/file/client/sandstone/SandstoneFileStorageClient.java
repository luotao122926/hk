package com.hk.common.file.client.sandstone;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.client.AbstractFileStorageClient;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageType;
import org.springframework.stereotype.Component;

/**
 * 杉岩文件存储客户端。
 *
 * @author hk
 * @date 2026-08-02 11:50:00
 */
@Component
public class SandstoneFileStorageClient extends AbstractFileStorageClient {
    @Override
    public FileStorageType getStorageType() {
        return FileStorageType.SANDSTONE;
    }

    @Override
    public FileInfo upload(FileUploadRequest request) {
        throw new ServiceException("杉岩文件上传需要接入杉岩 SDK 或 HTTP 客户端后启用");
    }

    @Override
    public FileDownloadResult download(FileDownloadRequest request) {
        throw new ServiceException("杉岩文件下载需要接入杉岩 SDK 或 HTTP 客户端后启用");
    }

    @Override
    public void delete(String fileKey) {
        throw new ServiceException("杉岩文件删除需要接入杉岩 SDK 或 HTTP 客户端后启用");
    }
}
