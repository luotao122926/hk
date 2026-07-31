package com.hk.common.file.client;

import com.hk.common.file.enums.FileStorageType;

/**
 * 文件存储类型提供接口。
 *
 * @author hk
 * @date 2026-07-29 10:05:00
 */
public interface FileStorageTyped {

    /**
     * 获取当前文件存储实现对应的存储类型。
     *
     * @return 文件存储类型
     */
    FileStorageType getStorageType();
}
