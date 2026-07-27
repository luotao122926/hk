package com.hk.algorithm.dispatch;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmDispatchMode;
import org.springframework.stereotype.Component;

/**
 * 等待定时扫描唤醒的算法调度策略。
 *
 * @author hk
 * @date 2026-07-27 18:40:00
 */
@Component
public class PollingAlgorithmDispatchStrategy implements AlgorithmDispatchStrategy {
    /**
     * 获取定时轮询调度方式。
     *
     * @return 定时轮询调度方式
     */
    @Override
    public AlgorithmDispatchMode getMode() {
        return AlgorithmDispatchMode.POLLING;
    }

    /**
     * 保持任务等待状态，由定时扫描统一触发。
     *
     * @param execution 算法执行日志
     */
    @Override
    public void dispatch(AlgorithmExecutionLog execution) {
    }

    /**
     * 保持后续任务等待状态，由定时扫描统一触发。
     *
     * @param laneKey 串行执行分组标识
     * @param executionId 触发唤醒的执行日志主键
     */
    @Override
    public void wake(String laneKey, Long executionId) {
    }
}
