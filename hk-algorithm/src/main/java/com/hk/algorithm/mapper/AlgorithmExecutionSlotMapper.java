package com.hk.algorithm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.algorithm.domain.AlgorithmExecutionSlot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 算法执行容量槽数据访问接口。
 *
 * @author hk
 * @date 2026-07-27 17:40:00
 */
@Mapper
public interface AlgorithmExecutionSlotMapper extends BaseMapper<AlgorithmExecutionSlot> {
    /**
     * 确保指定编号的容量槽存在。
     *
     * @param slotNo 容量槽顺序编号
     * @return 新增记录数
     */
    int ensureSlot(@Param("slotNo") int slotNo);

    /**
     * 锁定一个空闲容量槽。
     *
     * @return 空闲容量槽，不存在时返回空
     */
    AlgorithmExecutionSlot selectFreeForUpdate();

    /**
     * 绑定容量槽与执行任务。
     *
     * @param slotId 容量槽主键
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param workerId 执行节点标识
     * @param leaseExpireTime 租约到期时间
     * @return 更新记录数
     */
    int occupy(@Param("slotId") Long slotId,
               @Param("executionId") Long executionId,
               @Param("claimToken") String claimToken,
               @Param("workerId") String workerId,
               @Param("leaseExpireTime") LocalDateTime leaseExpireTime);

    /**
     * 根据执行任务和领取令牌释放容量槽。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @return 更新记录数
     */
    int release(@Param("executionId") Long executionId,
                @Param("claimToken") String claimToken);

    /**
     * 续租指定算法执行占用的容量槽。
     *
     * @param executionId 执行日志主键
     * @param claimToken 领取隔离令牌
     * @param leaseExpireTime 新的租约到期时间
     * @return 更新记录数
     */
    int renew(@Param("executionId") Long executionId,
              @Param("claimToken") String claimToken,
              @Param("leaseExpireTime") LocalDateTime leaseExpireTime);
}
