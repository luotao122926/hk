package com.hk.algorithm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.algorithm.mapper.AlgorithmExecutionSlotMapper;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 算法执行状态迁移服务。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Service
public class AlgorithmExecutionStateService {
    /**
     * 算法执行日志数据访问接口。
     */
    private final AlgorithmExecutionLogMapper executionMapper;
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;
    /**
     * 算法执行容量槽数据访问接口。
     */
    private final AlgorithmExecutionSlotMapper slotMapper;

    /**
     * 创建算法执行状态迁移服务。
     *
     * @param executionMapper 算法执行日志数据访问接口
     * @param properties 算法执行配置
     * @param slotMapper 算法执行容量槽数据访问接口
     */
    public AlgorithmExecutionStateService(AlgorithmExecutionLogMapper executionMapper,
                                          AlgorithmExecutionProperties properties,
                                          AlgorithmExecutionSlotMapper slotMapper) {
        this.executionMapper = executionMapper;
        this.properties = properties;
        this.slotMapper = slotMapper;
    }

    /**
     * 根据主键查询算法执行日志。
     *
     * @param executionId 执行日志主键
     * @return 算法执行日志
     */
    public AlgorithmExecutionLog getRequired(Long executionId) {
        AlgorithmExecutionLog execution = executionMapper.selectById(executionId);
        if (execution == null) {
            throw new ServiceException("算法执行日志不存在: " + executionId);
        }
        return execution;
    }

    /**
     * 查询算法执行日志列表。
     *
     * @param query 查询条件
     * @return 算法执行日志列表
     */
    public List<AlgorithmExecutionLog> list(AlgorithmExecutionLog query) {
        return executionMapper.selectList(new LambdaQueryWrapper<AlgorithmExecutionLog>()
                .eq(query.getExecutionId() != null, AlgorithmExecutionLog::getExecutionId, query.getExecutionId())
                .eq(query.getAlgorithmCode() != null, AlgorithmExecutionLog::getAlgorithmCode, query.getAlgorithmCode())
                .eq(query.getBusinessType() != null, AlgorithmExecutionLog::getBusinessType, query.getBusinessType())
                .eq(query.getExecutionStatus() != null, AlgorithmExecutionLog::getExecutionStatus,
                        query.getExecutionStatus())
                .orderByDesc(AlgorithmExecutionLog::getExecutionId));
    }

    /**
     * 将已创建的执行日志原子迁移到输入数据组装阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否获得输入数据组装权
     */
    public boolean beginAssembly(Long executionId) {
        return executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.CREATED.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ASSEMBLING.name())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将已生成输入文件的执行日志迁移到等待调度阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否更新成功
     */
    public boolean queueAfterAssembly(Long executionId) {
        return executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ASSEMBLING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.QUEUED.name())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将输入组装异常的执行日志收口为已完成异常结果。
     *
     * @param executionId  执行日志主键
     * @param errorMessage 输入组装异常说明
     */
    public void completeAssemblyFailure(Long executionId, String errorMessage) {
        executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .in(AlgorithmExecutionLog::getExecutionStatus,
                        AlgorithmExecutionStatus.CREATED.name(), AlgorithmExecutionStatus.ASSEMBLING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ABNORMAL.name())
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("version = version + 1")
                .setSql("update_time = now()"));
    }

    /**
     * 标记算法进程已经启动。
     *
     * @param executionId 执行日志主键
     * @param workerId 执行节点标识
     * @param pid 算法进程标识
     * @return 是否更新成功
     */
    public boolean markProcessStarted(Long executionId,
                                      String workerId,
                                      long pid) {
        LocalDateTime now = LocalDateTime.now();
        return executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(AlgorithmExecutionLog::getPid, pid)
                .set(AlgorithmExecutionLog::getStartTime, now)
                .set(AlgorithmExecutionLog::getHeartbeatTime, now)
                .set(AlgorithmExecutionLog::getLeaseExpireTime, now.plusSeconds(properties.getLeaseSeconds()))
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 保存状态文件中的最新运行状态并刷新租约。
     *
     * @param executionId 执行日志主键
     * @param workerId 执行节点标识
     * @param progress    算法执行进度
     */
    @Transactional(rollbackFor = Exception.class)
    public void observeStatus(Long executionId,
                              String workerId,
                              Integer progress) {
        LocalDateTime now = LocalDateTime.now();
        boolean updated = executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(progress != null, AlgorithmExecutionLog::getProgress, progress)
                .set(AlgorithmExecutionLog::getHeartbeatTime, now)
                .set(AlgorithmExecutionLog::getLeaseExpireTime, now.plusSeconds(properties.getLeaseSeconds()))
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
        if (updated) {
            slotMapper.renew(executionId, workerId, now.plusSeconds(properties.getLeaseSeconds()));
        }
    }

    /**
     * 刷新运行任务和容量槽的租约，不改变算法状态文件序号。
     *
     * @param executionId 执行日志主键
     * @param workerId 执行节点标识
     */
    @Transactional(rollbackFor = Exception.class)
    public void heartbeat(Long executionId, String workerId) {
        LocalDateTime leaseExpireTime = LocalDateTime.now().plusSeconds(properties.getLeaseSeconds());
        boolean updated = executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(AlgorithmExecutionLog::getHeartbeatTime, LocalDateTime.now())
                .set(AlgorithmExecutionLog::getLeaseExpireTime, leaseExpireTime)
                .setSql("update_time = now()")) > 0;
        if (updated) {
            slotMapper.renew(executionId, workerId, leaseExpireTime);
        }
    }

    /**
     * 查询当前节点需要监控的算法执行任务。
     *
     * @param workerId 执行节点标识
     * @return 需要监控的算法执行任务列表
     */
    public List<AlgorithmExecutionLog> selectMonitored(String workerId) {
        return executionMapper.selectMonitoredExecutions(workerId);
    }

    /**
     * 原子进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否更新成功
     */
    public boolean beginFinalizing(Long executionId) {
        return executionMapper.beginFinalizing(executionId) == 1;
    }

    /**
     * 在租约仍然过期时进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否成功抢占异常收口权
     */
    public boolean beginFinalizingExpired(Long executionId) {
        return executionMapper.beginFinalizingExpired(executionId) == 1;
    }

    /**
     * 将完成进程收口的任务标记为等待输出结果消费。
     *
     * @param execution 执行日志更新数据
     * @return 是否更新成功
     */
    public boolean markResultPending(AlgorithmExecutionLog execution) {
        return executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, execution.getExecutionId())
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.FINALIZING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getProgress, execution.getProgress())
                .set(AlgorithmExecutionLog::getErrorMessage, execution.getErrorMessage())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 原子获得算法输出结果消费权。
     *
     * @param executionId 执行日志主键
     * @return 是否获得结果消费权
     */
    public boolean beginResultProcessing(Long executionId) {
        return executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PROCESSING.name())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将结果处理中的任务更新为最终执行状态。
     *
     * @param executionId 执行日志主键
     * @param status 最终执行状态
     * @param errorMessage 结果或异常说明
     * @param progress 最终执行进度
     * @return 是否更新成功
     */
    public boolean completeResult(Long executionId,
                                  AlgorithmExecutionStatus status,
                                  String errorMessage,
                                  Integer progress) {
        if (!isTerminal(status)) {
            throw new ServiceException("不允许使用非终态结束算法执行: " + status);
        }
        return executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PROCESSING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, status.name())
                .set(progress != null, AlgorithmExecutionLog::getProgress, progress)
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将收口阶段的文件处理异常记录为最终异常状态。
     *
     * @param executionId 执行日志主键
     * @param errorMessage 异常说明
     */
    public void completeFinalizingFailure(Long executionId, String errorMessage) {
        executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .in(AlgorithmExecutionLog::getExecutionStatus,
                        AlgorithmExecutionStatus.FINALIZING.name(), AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ABNORMAL.name())
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("version = version + 1")
                .setSql("update_time = now()"));
    }

    /**
     * 判断执行状态是否为不可继续流转的最终状态。
     *
     * @param status 执行状态
     * @return 是否为最终状态
     */
    public boolean isTerminal(AlgorithmExecutionStatus status) {
        return status == AlgorithmExecutionStatus.SUCCESS
                || status == AlgorithmExecutionStatus.FAILED
                || status == AlgorithmExecutionStatus.CANCELLED
                || status == AlgorithmExecutionStatus.TIMEOUT
                || status == AlgorithmExecutionStatus.ABNORMAL;
    }

    /**
     * 请求终止尚未完成的算法执行。
     *
     * @param executionId 执行日志主键
     * @return 是否成功迁移到终止状态
     */
    public boolean requestTermination(Long executionId) {
        return executionMapper.requestTermination(executionId) == 1;
    }

    /**
     * 判断算法执行是否正在终止。
     *
     * @param executionId 执行日志主键
     * @return 是否正在终止
     */
    public boolean isTerminating(Long executionId) {
        return AlgorithmExecutionStatus.TERMINATING.name()
                .equals(getRequired(executionId).getExecutionStatus());
    }
}
