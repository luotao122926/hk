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
 * @date 2026-07-27 18:20:00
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
     * 根据幂等请求标识查询算法执行日志。
     *
     * @param requestId 幂等请求标识
     * @return 算法执行日志，不存在时返回空
     */
    public AlgorithmExecutionLog findByRequestId(String requestId) {
        return executionMapper.selectOne(new LambdaQueryWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getRequestId, requestId)
                .last("limit 1"));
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
     * 标记算法进程已经启动。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param pid 算法进程标识
     * @param statusPath 状态文件路径
     * @param outputPath 输出文件路径
     * @param logPath 运行日志路径
     * @return 是否更新成功
     */
    public boolean markProcessStarted(Long executionId,
                                      String claimToken,
                                      long pid,
                                      String statusPath,
                                      String outputPath,
                                      String logPath) {
        LocalDateTime now = LocalDateTime.now();
        return executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getClaimToken, claimToken)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.CLAIMED.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.PROCESS_STARTED.name())
                .set(AlgorithmExecutionLog::getPid, pid)
                .set(AlgorithmExecutionLog::getStatusLocalPath, statusPath)
                .set(AlgorithmExecutionLog::getOutputLocalPath, outputPath)
                .set(AlgorithmExecutionLog::getLogLocalPath, logPath)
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
     * @param claimToken 领取隔离令牌
     * @param sequence 状态文件递增序号
     * @param rawStatusCode 算法原始状态编码
     * @param progress 算法执行进度
     * @return 是否更新成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean observeStatus(Long executionId,
                                 String claimToken,
                                 Long sequence,
                                 String rawStatusCode,
                                 Integer progress) {
        LocalDateTime now = LocalDateTime.now();
        boolean updated = executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getClaimToken, claimToken)
                .in(AlgorithmExecutionLog::getExecutionStatus,
                        AlgorithmExecutionStatus.PROCESS_STARTED.name(), AlgorithmExecutionStatus.RUNNING.name())
                .and(wrapper -> wrapper.isNull(AlgorithmExecutionLog::getLastStatusSequence)
                        .or().lt(AlgorithmExecutionLog::getLastStatusSequence, sequence))
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(AlgorithmExecutionLog::getLastStatusSequence, sequence)
                .set(AlgorithmExecutionLog::getRawStatusCode, rawStatusCode)
                .set(progress != null, AlgorithmExecutionLog::getProgress, progress)
                .set(AlgorithmExecutionLog::getHeartbeatTime, now)
                .set(AlgorithmExecutionLog::getLeaseExpireTime, now.plusSeconds(properties.getLeaseSeconds()))
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
        if (updated) {
            slotMapper.renew(executionId, claimToken, now.plusSeconds(properties.getLeaseSeconds()));
        }
        return updated;
    }

    /**
     * 刷新运行任务和容量槽的租约，不改变算法状态文件序号。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @return 是否刷新成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean heartbeat(Long executionId, String claimToken) {
        LocalDateTime leaseExpireTime = LocalDateTime.now().plusSeconds(properties.getLeaseSeconds());
        boolean updated = executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getClaimToken, claimToken)
                .in(AlgorithmExecutionLog::getExecutionStatus,
                        AlgorithmExecutionStatus.PROCESS_STARTED.name(), AlgorithmExecutionStatus.RUNNING.name())
                .set(AlgorithmExecutionLog::getHeartbeatTime, LocalDateTime.now())
                .set(AlgorithmExecutionLog::getLeaseExpireTime, leaseExpireTime)
                .setSql("update_time = now()")) > 0;
        if (updated) {
            slotMapper.renew(executionId, claimToken, leaseExpireTime);
        }
        return updated;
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
     * 使用领取令牌进入文件制品收集阶段。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @return 是否更新成功
     */
    public boolean beginFinalizing(Long executionId, String claimToken) {
        return executionMapper.beginFinalizing(executionId, claimToken) == 1;
    }

    /**
     * 在租约仍然过期时使用领取令牌进入文件制品收集阶段。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @return 是否成功抢占异常收口权
     */
    public boolean beginFinalizingExpired(Long executionId, String claimToken) {
        return executionMapper.beginFinalizingExpired(executionId, claimToken) == 1;
    }

    /**
     * 将文件制品收集完成的任务标记为执行完成。
     *
     * @param execution 执行日志更新数据
     * @param claimToken 领取隔离令牌
     * @return 是否更新成功
     */
    public boolean complete(AlgorithmExecutionLog execution, String claimToken) {
        return executionMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, execution.getExecutionId())
                .eq(AlgorithmExecutionLog::getClaimToken, claimToken)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.FINALIZING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.COMPLETED.name())
                .set(AlgorithmExecutionLog::getAlgorithmResultCode, execution.getAlgorithmResultCode())
                .set(AlgorithmExecutionLog::getRawStatusCode, execution.getRawStatusCode())
                .set(AlgorithmExecutionLog::getProgress, execution.getProgress())
                .set(AlgorithmExecutionLog::getOutputArtifactId, execution.getOutputArtifactId())
                .set(AlgorithmExecutionLog::getStatusArtifactId, execution.getStatusArtifactId())
                .set(AlgorithmExecutionLog::getLogArtifactId, execution.getLogArtifactId())
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .set(AlgorithmExecutionLog::getErrorMessage, execution.getErrorMessage())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }
}
