package com.hk.algorithm.component;

import com.hk.algorithm.domain.model.ClaimedAlgorithmExecution;

/**
 * 单个业务类型的算法进程启动和终止能力。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public interface AlgorithmProcessHandler extends AlgorithmBusinessComponent {

    /**
     * 启动已经完成数据库领取的算法任务。
     *
     * @param claimedExecution 已领取算法执行任务
     */
    void start(ClaimedAlgorithmExecution claimedExecution);

    /**
     * 尝试终止当前节点持有的算法进程。
     *
     * @param executionId 执行日志主键
     */
    void terminate(Long executionId);
}
