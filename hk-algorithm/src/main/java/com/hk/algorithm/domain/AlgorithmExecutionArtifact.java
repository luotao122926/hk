package com.hk.algorithm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 算法执行文件制品实体。
 *
 * @author hk
 * @date 2026-07-27 17:10:00
 */
@Getter
@Setter
@TableName("algorithm_execution_artifact")
public class AlgorithmExecutionArtifact extends BaseEntity {
    /**
     * 文件制品主键。
     */
    @TableId(value = "artifact_id", type = IdType.AUTO)
    private Long artifactId;
    /**
     * 算法执行日志主键。
     */
    private Long executionId;
    /**
     * 文件制品类型。
     */
    private String artifactType;
    /**
     * 文件存储策略类型。
     */
    private String storageType;
    /**
     * 文件读取方式。
     */
    private String readMode;
    /**
     * 文件存储配置编码。
     */
    private String storageConfigCode;
    /**
     * 文件存储唯一标识。
     */
    private String fileKey;
    /**
     * 文件访问地址。
     */
    private String fileUrl;
    /**
     * 文件原始名称。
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
    /**
     * 文件内容校验值。
     */
    private String checksum;
    /**
     * 文件保存状态。
     */
    private String storeStatus;
    /**
     * 文件产生时的本地路径。
     */
    private String sourcePath;
    /**
     * 文件保存异常说明。
     */
    private String errorMessage;
}
