package com.hk.common.file.strategy.sandstone;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.domain.FileDownloadRequest;
import com.hk.common.file.domain.FileDownloadResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.domain.FileUploadRequest;
import com.hk.common.file.enums.FileStorageType;
import com.hk.common.file.strategy.AbstractFileStorageStrategy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 杉岩文件存储策略。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Component
@ConditionalOnProperty(prefix = "hk.file", name = "storage-type", havingValue = "sandstone")
public class SandstoneFileStorageStrategy extends AbstractFileStorageStrategy {
    @Override
    public String getStorageType() {
        return FileStorageType.SANDSTONE.getCode();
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
