package com.hk.common.file.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 文件存储结果信息。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Setter
@Getter
public class FileInfo {

    /**
     * 文件存储唯一标识。
     */
    private String fileKey;

    /**
     * 文件原始名称。
     */
    private String originalName;

    /**
     * 文件访问地址。
     */
    private String url;

    /**
     * 文件存储方式。
     */
    private String storageType;

    /**
     * 文件内容类型。
     */
    private String contentType;

    /**
     * 文件字节大小。
     */
    private Long fileSize;

}
