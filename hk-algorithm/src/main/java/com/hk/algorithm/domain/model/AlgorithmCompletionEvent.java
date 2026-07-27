package com.hk.algorithm.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 算法执行完成事件。
 *
 * @author hk
 * @date 2026-07-27 17:20:00
 */
@Getter
@Setter
public class AlgorithmCompletionEvent {
    /**
     * 完成事件唯一标识。
     */
    private String eventId;
    /**
     * 算法执行日志主键。
     */
    private Long executionId;
    /**
     * 算法编码。
     */
    private String algorithmCode;
    /**
     * 业务类型。
     */
    private String businessType;
    /**
     * 业务主键。
     */
    private String businessId;
    /**
     * 算法最终结果编码。
     */
    private String algorithmResultCode;
    /**
     * 输出文件制品主键。
     */
    private Long outputArtifactId;
    /**
     * 状态文件制品主键。
     */
    private Long statusArtifactId;
    /**
     * 运行日志文件制品主键。
     */
    private Long logArtifactId;
    /**
     * Feign 完成回调配置编码。
     */
    private String callbackCode;
    /**
     * 算法执行完成时间。
     */
    private LocalDateTime completedAt;
}
