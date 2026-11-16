package com.hk.algorithm.domain.model;

import lombok.Getter;
import lombok.Setter;

/**
 * 算法状态文件内容模型。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Getter
@Setter
public class AlgorithmStatusFile {

    /**
     * 算法执行日志主键。
     */
    private Long executionId;

    /**
     * 算法原始状态编码。
     */
    private String statusCode;

    /**
     * 算法执行进度百分比。
     */
    private Integer progress;

    /**
     * 算法状态说明。
     */
    private String message;
}
