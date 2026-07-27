package com.hk.algorithm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 算法执行日志数据访问接口。
 *
 * @author hk
 * @date 2026-07-27 17:40:00
 */
@Mapper
public interface AlgorithmExecutionLogMapper extends BaseMapper<AlgorithmExecutionLog> {
    /**
     * 锁定指定串行分组中最早且前序已完成的等待任务。
     *
     * @param laneKey 串行执行分组标识
     * @return 可领取的执行日志，不存在时返回空
     */
    AlgorithmExecutionLog selectEligibleForUpdate(@Param("laneKey") String laneKey);

    /**
     * 将等待任务原子更新为已领取状态。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param workerId 执行节点标识
     * @param slotId 容量槽主键
     * @param leaseExpireTime 租约到期时间
     * @return 更新记录数
     */
    int claim(@Param("executionId") Long executionId,
              @Param("claimToken") String claimToken,
              @Param("workerId") String workerId,
              @Param("slotId") Long slotId,
              @Param("leaseExpireTime") LocalDateTime leaseExpireTime);

    /**
     * 查询存在等待任务的串行分组。
     *
     * @param limit 最大返回数量
     * @return 串行分组标识列表
     */
    List<String> selectQueuedLaneKeys(@Param("limit") int limit);

    /**
     * 查询当前节点负责监控的运行任务。
     *
     * @param workerId 执行节点标识
     * @return 运行任务列表
     */
    List<AlgorithmExecutionLog> selectMonitoredExecutions(@Param("workerId") String workerId);

    /**
     * 查询租约已经到期且尚未完成的执行任务。
     *
     * @param limit 最大返回数量
     * @return 租约到期的执行任务列表
     */
    List<AlgorithmExecutionLog> selectExpiredExecutions(@Param("limit") int limit);

    /**
     * 使用领取令牌进入文件制品收集阶段。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @return 更新记录数
     */
    int beginFinalizing(@Param("executionId") Long executionId,
                        @Param("claimToken") String claimToken);

    /**
     * 仅在执行租约仍然过期时抢占异常收口权。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @return 更新记录数
     */
    int beginFinalizingExpired(@Param("executionId") Long executionId,
                               @Param("claimToken") String claimToken);
}
