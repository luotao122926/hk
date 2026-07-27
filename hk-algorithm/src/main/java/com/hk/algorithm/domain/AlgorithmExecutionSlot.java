package com.hk.algorithm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 算法执行分布式容量槽实体。
 *
 * @author hk
 * @date 2026-07-27 17:10:00
 */
@Getter
@Setter
@TableName("algorithm_execution_slot")
public class AlgorithmExecutionSlot {
    /**
     * 容量槽主键。
     */
    @TableId(value = "slot_id", type = IdType.AUTO)
    private Long slotId;
    /**
     * 容量槽顺序编号。
     */
    private Integer slotNo;
    /**
     * 容量槽状态。
     */
    private String slotStatus;
    /**
     * 当前占用容量槽的执行日志主键。
     */
    private Long executionId;
    /**
     * 当前占用容量槽的领取令牌。
     */
    private String claimToken;
    /**
     * 当前占用容量槽的执行节点。
     */
    private String workerId;
    /**
     * 容量槽租约到期时间。
     */
    private LocalDateTime leaseExpireTime;
    /**
     * 容量槽更新时间。
     */
    private LocalDateTime updateTime;
}
