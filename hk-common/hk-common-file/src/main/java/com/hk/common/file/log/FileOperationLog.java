package com.hk.common.file.log;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.file.enums.FileOperationStatus;
import com.hk.common.file.enums.FileOperationType;
import lombok.Getter;
import lombok.Setter;

/**
 * 文件操作日志对象。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Setter
@Getter
@TableName("sys_file_operation_log")
public class FileOperationLog extends BaseEntity {
    /**
     * 文件操作日志标识。
     */
    @TableId(value = "file_log_id", type = IdType.AUTO)
    private Long fileLogId;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 文件操作类型。
     */
    private FileOperationType operationType;

    /**
     * 文件操作状态。
     */
    private FileOperationStatus status;

    /**
     * 文件存储方式。
     */
    private String storageType;

    /**
     * 文件下载方式。
     */
    private String downloadType;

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

    /**
     * 错误消息。
     */
    private String errorMessage;

    /**
     * 执行耗时毫秒数。
     */
    private Long costTime;

    /**
     * 操作人员名称。
     */
    private String operName;

}
