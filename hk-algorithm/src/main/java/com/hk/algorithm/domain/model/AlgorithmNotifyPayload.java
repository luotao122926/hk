package com.hk.algorithm.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 算法解析完成提醒消息内容。
 *
 * @author hk
 * @date 2026-07-27 17:20:00
 */
@Getter
@Setter
public class AlgorithmNotifyPayload {
    /**
     * 算法执行日志主键。
     */
    private Long executionId;
    /**
     * 算法编码。
     */
    private String algorithmCode;
    /**
     * 算法最终结果编码。
     */
    private String algorithmResultCode;
    /**
     * 业务解析结果。
     */
    private String parseResult;
    /**
     * 消息提示类型。
     */
    private String promptType;
    /**
     * 消息标题。
     */
    private String title;
    /**
     * 消息正文。
     */
    private String message;
    /**
     * 输出文件制品主键。
     */
    private Long outputArtifactId;
    /**
     * 解析完成时间。
     */
    private LocalDateTime completedAt;
}
