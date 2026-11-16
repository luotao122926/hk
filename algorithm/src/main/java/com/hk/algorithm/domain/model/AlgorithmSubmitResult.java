package com.hk.algorithm.domain.model;

/**
 * 算法执行提交结果。
 *
 * @param executionId     算法执行日志主键。
 * @param executionStatus 当前执行生命周期状态。
 * @author hk
 * @date 2026-07-27 17:20:00
 */
public record AlgorithmSubmitResult(Long executionId, String executionStatus) {
}
