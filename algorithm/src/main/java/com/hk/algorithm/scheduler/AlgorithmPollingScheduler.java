package com.hk.algorithm.scheduler;

import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 算法等待任务定时调度器。
 *
 * @author hk
 * @date 2026-07-28 17:23:35
 */
@Component
public class AlgorithmPollingScheduler {
    /**
     * 算法执行调度协调器。
     */
    private final AlgorithmExecutionCoordinator coordinator;

    /**
     * 创建算法等待任务定时调度器。
     *
     * @param coordinator 算法执行调度协调器
     */
    public AlgorithmPollingScheduler(AlgorithmExecutionCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    /**
     * 扫描等待任务并尝试领取可执行任务。
     */
    @Scheduled(fixedDelayString = "${hk.algorithm.polling-interval-millis:30000}")
    public void dispatchQueuedExecutions() {
        coordinator.dispatchAvailable();
    }
}
