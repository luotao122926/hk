package com.hk.algorithm.dispatch;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmDispatchMode;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import org.springframework.stereotype.Component;

/**
 * 直接唤醒算法协调器的调度策略。
 *
 * @author hk
 * @date 2026-07-27 18:40:00
 */
@Component
public class DirectAlgorithmDispatchStrategy implements AlgorithmDispatchStrategy {
    /**
     * 算法执行调度协调器。
     */
    private final AlgorithmExecutionCoordinator coordinator;

    /**
     * 创建直接调度策略。
     *
     * @param coordinator 算法执行调度协调器
     */
    public DirectAlgorithmDispatchStrategy(AlgorithmExecutionCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    /**
     * 获取直接调度方式。
     *
     * @return 直接调度方式
     */
    @Override
    public AlgorithmDispatchMode getMode() {
        return AlgorithmDispatchMode.DIRECT;
    }

    /**
     * 立即尝试调度新进入等待状态的任务。
     *
     * @param execution 算法执行日志
     */
    @Override
    public void dispatch(AlgorithmExecutionLog execution) {
        coordinator.tryDispatch(execution.getLaneKey());
    }

    /**
     * 立即尝试调度同一串行分组中的下一条任务。
     *
     * @param laneKey 串行执行分组标识
     * @param executionId 触发唤醒的执行日志主键
     */
    @Override
    public void wake(String laneKey, Long executionId) {
        coordinator.tryDispatch(laneKey);
    }
}
