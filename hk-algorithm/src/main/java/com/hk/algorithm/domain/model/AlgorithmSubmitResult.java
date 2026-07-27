package com.hk.algorithm.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 算法执行提交结果。
 *
 * @author hk
 * @date 2026-07-27 17:20:00
 */
@Getter
@AllArgsConstructor
public class AlgorithmSubmitResult {
    /**
     * 算法执行日志主键。
     */
    private final Long executionId;
    /**
     * 当前执行生命周期状态。
     */
    private final String executionStatus;
}
