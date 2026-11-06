package com.hk.algorithm.mapper;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.dto.AlgorithmExecutionLogDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 算法执行日志数据访问接口。
 *
 * @author hk
 * @date 2026-07-28 17:23:35
 */
@Mapper
public interface AlgorithmExecutionLogMapper extends BatchMapper<AlgorithmExecutionLog> {

    /**
     * 根据数据传输对象查询算法执行日志列表。
     *
     * @param query 查询条件
     * @return 算法执行日志列表
     */
    List<AlgorithmExecutionLog> selectExecutionList(AlgorithmExecutionLogDTO query);

    /**
     * 锁定全局最早的等待任务。
     *
     * @return 可领取的执行日志，不存在时返回空
     */
    AlgorithmExecutionLog selectEligibleForUpdate();

    /**
     * 将等待任务原子更新为运行状态并绑定执行节点。
     *
     * @param executionId     执行日志主键
     * @param workerId        执行节点标识
     * @param leaseExpireTime 租约到期时间
     * @return 更新记录数
     */
    int claim(@Param("executionId") Long executionId,
              @Param("workerId") String workerId,
              @Param("leaseExpireTime") LocalDateTime leaseExpireTime);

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
     * 原子进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 更新记录数
     */
    int beginFinalizing(@Param("executionId") Long executionId);

    /**
     * 仅在执行租约仍然过期时抢占异常收口权。
     *
     * @param executionId 执行日志主键
     * @return 更新记录数
     */
    int beginFinalizingExpired(@Param("executionId") Long executionId);

    /**
     * 修改尚未完成任务的执行状态；未启动任务直接取消，运行任务进入终止中状态。
     *
     * @param executionId 执行日志主键
     * @return 更新记录数
     */
    int requestTermination(@Param("executionId") Long executionId);
}
