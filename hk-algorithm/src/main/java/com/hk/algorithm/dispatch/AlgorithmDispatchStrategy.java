package com.hk.algorithm.dispatch;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmDispatchMode;

/**
 * 算法调度触发策略。
 *
 * @author hk
 * @date 2026-07-27 18:40:00
 */
public interface AlgorithmDispatchStrategy {
    /**
     * 获取调度触发方式。
     *
     * @return 调度触发方式
     */
    AlgorithmDispatchMode getMode();

    /**
     * 在任务进入等待状态后触发调度。
     *
     * @param execution 算法执行日志
     */
    void dispatch(AlgorithmExecutionLog execution);

    /**
     * 在当前任务完成后唤醒同一串行分组。
     *
     * @param laneKey 串行执行分组标识
     * @param executionId 触发唤醒的执行日志主键
     */
    void wake(String laneKey, Long executionId);
}
