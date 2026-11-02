package com.hk.common.file.domain;

import lombok.Getter;
import lombok.Setter;

import java.io.InputStream;

/**
 * 文件下载结果。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Setter
@Getter
public class FileDownloadResult {

    /**
     * 文件输入流。
     */
    private InputStream inputStream;

    /**
     * 文件下载地址。
     */
    private String downloadUrl;

    /**
     * 文件名称。
     */
    private String fileName;

    /**
     * 文件内容类型。
     */
    private String contentType;

    /**
     * 文件字节大小。
     */
    private Long fileSize;

}
