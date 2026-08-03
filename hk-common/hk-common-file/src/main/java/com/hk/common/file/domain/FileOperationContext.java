package com.hk.common.file.domain;

import com.hk.common.file.enums.FileOperationType;
import lombok.Getter;
import lombok.Setter;

/**
 * 文件执行上下文。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Setter
@Getter
public class FileOperationContext {
    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 文件操作类型。
     */
    private FileOperationType operationType;

    /**
     * 操作人员名称。
     */
    private String operName;

    /**
     * 文件名称。
     */
    private String fileName;

    /**
     * 文件存储唯一标识。
     */
    private String fileKey;

    /**
     * 文件访问地址。
     */
    private String fileUrl;

    /**
     * 文件字节大小。
     */
    private Long fileSize;

    /**
     * 数据总数量。
     */
    private Integer totalCount;

    /**
     * 成功数据数量。
     */
    private Integer successCount;

    /**
     * 失败数据数量。
     */
    private Integer errorCount;

}
