package com.hk.common.file.enums;

import lombok.Getter;

/**
 * 文件存储方式枚举。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Getter
public enum FileStorageType {
    /**
     * 本地文件存储。
     */
    LOCAL("local"),

    /**
     * MinIO 对象存储。
     */
    MINIO("minio"),

    /**
     * 杉岩对象存储。
     */
    SANDSTONE("sandstone"),

    /**
     * 远程服务器SFTP存储。
     */
    REMOTE_SERVER("remote-server");


    /**
     * 配置文件中的存储类型编码。
     */
    private final String code;

    FileStorageType(String code) {
        this.code = code;
    }

}
