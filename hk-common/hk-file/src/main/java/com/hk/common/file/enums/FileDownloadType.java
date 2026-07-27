package com.hk.common.file.enums;

/**
 * 文件下载方式枚举。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
public enum FileDownloadType {
    /**
     * 后端流式下载。
     */
    STREAM("stream"),

    /**
     * 重定向到可访问地址。
     */
    REDIRECT("redirect"),

    /**
     * 使用临时签名地址下载。
     */
    PRESIGNED("presigned");

    /**
     * 配置文件中的下载类型编码。
     */
    private final String code;

    FileDownloadType(String code) {
        this.code = code;
    }

    /**
     * 获取配置文件中的下载类型编码。
     *
     * @return 下载类型编码
     */
    public String getCode() {
        return code;
    }
}
