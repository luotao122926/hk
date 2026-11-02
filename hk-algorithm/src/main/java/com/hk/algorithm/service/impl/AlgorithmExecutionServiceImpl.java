package com.hk.algorithm.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.dto.AlgorithmExecutionLogDTO;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.algorithm.service.IAlgorithmExecutionService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.algorithm.domain.vo.AlgorithmExecutionLogVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 算法执行标准服务实现，统一管理执行日志和状态迁移。
 *
 * @author hk
 * @date 2026-07-31 09:45:00
 */
@Service
public class AlgorithmExecutionServiceImpl
        extends BaseServiceImpl<AlgorithmExecutionLogMapper, AlgorithmExecutionLog, AlgorithmExecutionLogVO>
        implements IAlgorithmExecutionService {
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * 创建算法执行标准服务实现。
     *
     * @param properties 算法执行配置
     */
    public AlgorithmExecutionServiceImpl(AlgorithmExecutionProperties properties) {
        this.properties = properties;
    }

    /**
     * 创建新的算法执行日志。
     *
     * @param execution 待创建的算法执行日志
     */
    @Override
    public void create(AlgorithmExecutionLog execution) {
        if (baseMapper.insert(execution) != 1) {
            throw new ServiceException("算法执行日志创建失败: " + execution.getExecutionId());
        }
    }

    /**
     * 根据主键查询算法执行日志。
     *
     * @param executionId 执行日志主键
     * @return 算法执行日志
     */
    @Override
    public AlgorithmExecutionLog getRequired(Long executionId) {
        AlgorithmExecutionLog execution = baseMapper.selectById(executionId);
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
    @Override
    public List<AlgorithmExecutionLog> list(AlgorithmExecutionLogDTO query) {
        return baseMapper.selectExecutionList(query);
    }

    /**
     * 锁定全局最早的等待执行日志。
     *
     * @return 可领取的执行日志，不存在时返回空
     */
    @Override
    public AlgorithmExecutionLog selectEligibleForUpdate() {
        return baseMapper.selectEligibleForUpdate();
    }

    /**
     * 将等待任务原子更新为运行状态并绑定执行节点。
     *
     * @param executionId     执行日志主键
     * @param workerId        执行节点标识
     * @param leaseExpireTime 执行租约到期时间
     * @return 是否领取成功
     */
    @Override
    public boolean claim(Long executionId,
                         String workerId,
                         LocalDateTime leaseExpireTime) {
        return baseMapper.claim(executionId, workerId, leaseExpireTime) == 1;
    }

    /**
     * 查询租约已经过期且尚未完成的算法执行日志。
     *
     * @param limit 最大返回数量
     * @return 过期执行日志列表
     */
    @Override
    public List<AlgorithmExecutionLog> selectExpired(int limit) {
        return baseMapper.selectExpiredExecutions(limit);
    }

    /**
     * 将已创建的执行日志原子迁移到输入数据组装阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否获得输入数据组装权
     */
    @Override
    public boolean beginAssembly(Long executionId) {
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.CREATED.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ASSEMBLING.name())
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将已生成输入文件的执行日志迁移到等待调度阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否更新成功
     */
    @Override
    public boolean queueAfterAssembly(Long executionId) {
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ASSEMBLING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.QUEUED.name())
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将输入组装异常的执行日志收口为已完成异常结果。
     *
     * @param executionId  执行日志主键
     * @param errorMessage 输入组装异常说明
     */
    @Override
    public void completeAssemblyFailure(Long executionId, String errorMessage) {
        baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .in(AlgorithmExecutionLog::getExecutionStatus,
                        AlgorithmExecutionStatus.CREATED.name(), AlgorithmExecutionStatus.ASSEMBLING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ABNORMAL.name())
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("update_time = now()"));
    }

    /**
     * 标记算法进程已经启动。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     * @param pid         算法进程标识
     * @return 是否更新成功
     */
    @Override
    public boolean markProcessStarted(Long executionId,
                                      String workerId,
                                      long pid) {
        LocalDateTime now = LocalDateTime.now();
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(AlgorithmExecutionLog::getPid, pid)
                .set(AlgorithmExecutionLog::getStartTime, now)
                .set(AlgorithmExecutionLog::getHeartbeatTime, now)
                .set(AlgorithmExecutionLog::getLeaseExpireTime, now.plusSeconds(properties.getLeaseSeconds()))
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 保存状态文件中的最新运行状态并刷新租约。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     * @param progress    算法执行进度
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void observeStatus(Long executionId,
                              String workerId,
                              Integer progress) {
        LocalDateTime now = LocalDateTime.now();
        baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(progress != null, AlgorithmExecutionLog::getProgress, progress)
                .set(AlgorithmExecutionLog::getHeartbeatTime, now)
                .set(AlgorithmExecutionLog::getLeaseExpireTime, now.plusSeconds(properties.getLeaseSeconds()))
                .setSql("update_time = now()"));
    }

    /**
     * 刷新运行任务的数据库租约，不改变算法状态文件内容。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void heartbeat(Long executionId, String workerId) {
        LocalDateTime leaseExpireTime = LocalDateTime.now().plusSeconds(properties.getLeaseSeconds());
        baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(AlgorithmExecutionLog::getHeartbeatTime, LocalDateTime.now())
                .set(AlgorithmExecutionLog::getLeaseExpireTime, leaseExpireTime)
                .setSql("update_time = now()"));
    }

    /**
     * 查询当前节点需要监控的算法执行任务。
     *
     * @param workerId 执行节点标识
     * @return 需要监控的算法执行任务列表
     */
    @Override
    public List<AlgorithmExecutionLog> selectMonitored(String workerId) {
        return baseMapper.selectMonitoredExecutions(workerId);
    }

    /**
     * 原子进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否更新成功
     */
    @Override
    public boolean beginFinalizing(Long executionId) {
        return baseMapper.beginFinalizing(executionId) == 1;
    }

    /**
     * 在租约仍然过期时进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否成功抢占异常收口权
     */
    @Override
    public boolean beginFinalizingExpired(Long executionId) {
        return baseMapper.beginFinalizingExpired(executionId) == 1;
    }

    /**
     * 将完成进程收口的任务标记为等待输出结果消费。
     *
     * @param execution 执行日志更新数据
     * @return 是否更新成功
     */
    @Override
    public boolean markResultPending(AlgorithmExecutionLog execution) {
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, execution.getExecutionId())
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.FINALIZING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getProgress, execution.getProgress())
                .set(AlgorithmExecutionLog::getErrorMessage, execution.getErrorMessage())
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 原子获得算法输出结果消费权。
     *
     * @param executionId 执行日志主键
     * @return 是否获得结果消费权
     */
    @Override
    public boolean beginResultProcessing(Long executionId) {
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PROCESSING.name())
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将结果处理中的任务更新为最终执行状态。
     *
     * @param executionId    执行日志主键
     * @param status         最终执行状态
     * @param errorMessage   结果或异常说明
     * @param progress       最终执行进度
     * @param archiveFileKey 最终执行归档文件标识
     * @return 是否更新成功
     */
    @Override
    public boolean completeResult(Long executionId,
                                  AlgorithmExecutionStatus status,
                                  String errorMessage,
                                  Integer progress,
                                  String archiveFileKey) {
        if (!isTerminal(status)) {
            throw new ServiceException("不允许使用非终态结束算法执行: " + status);
        }
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PROCESSING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, status.name())
                .set(progress != null, AlgorithmExecutionLog::getProgress, progress)
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(archiveFileKey != null, AlgorithmExecutionLog::getArchiveFileKey, archiveFileKey)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将收口阶段的文件处理异常记录为最终异常状态。
     *
     * @param executionId  执行日志主键
     * @param errorMessage 异常说明
     */
    @Override
    public void completeFinalizingFailure(Long executionId, String errorMessage) {
        baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .in(AlgorithmExecutionLog::getExecutionStatus,
                        AlgorithmExecutionStatus.FINALIZING.name(), AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ABNORMAL.name())
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("update_time = now()"));
    }

    /**
     * 判断执行状态是否为不可继续流转的最终状态。
     *
     * @param status 执行状态
     * @return 是否为最终状态
     */
    @Override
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
    @Override
    public boolean requestTermination(Long executionId) {
        return baseMapper.requestTermination(executionId) == 1;
    }

}
