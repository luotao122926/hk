package com.hk.algorithm.service;

import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.AlgorithmExecutionSlot;
import com.hk.algorithm.domain.model.ClaimedAlgorithmExecution;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.algorithm.mapper.AlgorithmExecutionSlotMapper;
import com.hk.algorithm.support.AlgorithmWorkerIdentity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 算法执行任务原子领取服务。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Service
public class AlgorithmExecutionClaimService {
    /**
     * 算法执行日志数据访问接口。
     */
    private final AlgorithmExecutionLogMapper executionMapper;
    /**
     * 算法执行容量槽数据访问接口。
     */
    private final AlgorithmExecutionSlotMapper slotMapper;
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;
    /**
     * 当前执行节点标识提供器。
     */
    private final AlgorithmWorkerIdentity workerIdentity;

    /**
     * 创建算法执行任务原子领取服务。
     *
     * @param executionMapper 算法执行日志数据访问接口
     * @param slotMapper 算法执行容量槽数据访问接口
     * @param properties 算法执行配置
     * @param workerIdentity 当前执行节点标识提供器
     */
    public AlgorithmExecutionClaimService(AlgorithmExecutionLogMapper executionMapper,
                                          AlgorithmExecutionSlotMapper slotMapper,
                                          AlgorithmExecutionProperties properties,
                                          AlgorithmWorkerIdentity workerIdentity) {
        this.executionMapper = executionMapper;
        this.slotMapper = slotMapper;
        this.properties = properties;
        this.workerIdentity = workerIdentity;
    }

    /**
     * 原子领取指定业务类型中的下一条可执行任务。
     *
     * @param businessType 业务类型
     * @return 已领取任务，无容量或无任务时返回空
     */
    @Transactional(rollbackFor = Exception.class)
    public ClaimedAlgorithmExecution claimNext(String businessType) {
        AlgorithmExecutionSlot slot = slotMapper.selectFreeForUpdate();
        if (slot == null) {
            return null;
        }
        AlgorithmExecutionLog execution = executionMapper.selectEligibleForUpdate(businessType);
        if (execution == null) {
            return null;
        }
        LocalDateTime leaseExpireTime = LocalDateTime.now().plusSeconds(properties.getLeaseSeconds());
        int claimed = executionMapper.claim(execution.getExecutionId(),
                workerIdentity.getWorkerId(), slot.getSlotId(), leaseExpireTime);
        if (claimed != 1) {
            return null;
        }
        int occupied = slotMapper.occupy(slot.getSlotId(), execution.getExecutionId(),
                workerIdentity.getWorkerId(), leaseExpireTime);
        if (occupied != 1) {
            throw new IllegalStateException("算法执行容量槽绑定失败: " + slot.getSlotId());
        }
        execution.setExecutionStatus("RUNNING");
        execution.setWorkerId(workerIdentity.getWorkerId());
        execution.setSlotId(slot.getSlotId());
        execution.setLeaseExpireTime(leaseExpireTime);
        return new ClaimedAlgorithmExecution(execution, slot.getSlotId());
    }
}
