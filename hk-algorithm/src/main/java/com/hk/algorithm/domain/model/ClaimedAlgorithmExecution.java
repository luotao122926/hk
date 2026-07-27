package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 已领取算法执行任务。
 *
 * @author hk
 * @date 2026-07-27 17:20:00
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
    /**
     * 本次领取隔离令牌。
     */
    private final String claimToken;
}
