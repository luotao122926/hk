package com.hk.algorithm.scheduler;

import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 算法等待任务定时调度器。
 *
 * @author hk
 * @date 2026-07-28 17:23:35
 */
@Component
public class AlgorithmPollingScheduler {
    /**
     * 算法执行日志数据访问接口。
     */
    private final AlgorithmExecutionLogMapper executionMapper;
    /**
     * 算法执行调度协调器。
     */
    private final AlgorithmExecutionCoordinator coordinator;
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * 创建算法等待任务定时调度器。
     *
     * @param executionMapper 算法执行日志数据访问接口
     * @param coordinator 算法执行调度协调器
     * @param properties 算法执行配置
     */
    public AlgorithmPollingScheduler(AlgorithmExecutionLogMapper executionMapper,
                                     AlgorithmExecutionCoordinator coordinator,
                                     AlgorithmExecutionProperties properties) {
        this.executionMapper = executionMapper;
        this.coordinator = coordinator;
        this.properties = properties;
    }

    /**
     * 扫描等待任务并尝试领取可执行任务。
     */
    @Scheduled(fixedDelayString = "${hk.algorithm.polling-interval-millis:30000}")
    public void dispatchQueuedExecutions() {
        List<String> businessTypes = executionMapper.selectQueuedBusinessTypes(properties.getPollingBatchSize());
        for (String businessType : businessTypes) {
            coordinator.tryDispatch(businessType);
        }
    }
}
