package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 已领取算法执行任务。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Getter
@AllArgsConstructor
public class ClaimedAlgorithmExecution {
    /**
     * 已领取的执行日志。
     */
    private final AlgorithmExecutionLog execution;
    /**
     * 本次领取分配的容量槽主键。
     */
    private final Long slotId;
}
