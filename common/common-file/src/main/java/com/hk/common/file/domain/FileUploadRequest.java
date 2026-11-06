package com.hk.common.file.domain;

import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.enums.FileStorageType;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

/**
 * 文件上传请求。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Data
public class FileUploadRequest {

    /**
     * 表单上传文件对象。
     */
    private MultipartFile multipartFile;

    /**
     * 文件输入流。
     */
    private InputStream inputStream;

    /**
     * 文件原始名称。
     */
    private String originalName;

    /**
     * 文件内容类型。
     */
    private String contentType;

    /**
     * 文件字节大小。
     */
    private Long fileSize;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 文件业务存储目录。
     */
    private FileStorageEnum fileStorage;

    /**
     * 文件服务器存储方式，为空时使用系统默认文件服务器。
     */
    private FileStorageType storageType;

    /**
     * 调用方指定的目标文件标识，为空时仍由存储策略自动生成。
     */
    private String targetFileKey;

    /**
     * 批量上传的文件集合。
     */
    private List<MultipartFile> multipartFiles;

    /**
     * 批量上传时的最大并发数。
     */
    private Integer batchSize = 10;
}
