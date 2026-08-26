package com.hk.algorithm.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 算法执行日志查询数据传输对象。
 *
 * @author hk
 * @date 2026-08-17 16:30:00
 */
@Getter
@Setter
public class AlgorithmExecutionLogDTO extends BaseDTO {

    /**
     * 执行日志主键。
     */
    private Long executionId;

    /**
     * 算法编码。
     */
    private String algorithmCode;

    /**
     * 业务类型。
     */
    private String businessType;

    /**
     * 执行生命周期状态。
     */
    private String executionStatus;

    /**
     * 算法执行进度百分比。
     */
    private Integer progress;

    /**
     * 执行节点标识。
     */
    private String workerId;

    /**
     * 算法进程标识。
     */
    private Long pid;

    /**
     * 执行租约到期时间。
     */
    private LocalDateTime leaseExpireTime;

    /**
     * 执行租约到期时间范围开始值。
     */
    private LocalDateTime leaseExpireTimeStart;

    /**
     * 执行租约到期时间范围结束值。
     */
    private LocalDateTime leaseExpireTimeEnd;

    /**
     * 最近一次状态监控心跳时间。
     */
    private LocalDateTime heartbeatTime;

    /**
     * 状态监控心跳时间范围开始值。
     */
    private LocalDateTime heartbeatTimeStart;

    /**
     * 状态监控心跳时间范围结束值。
     */
    private LocalDateTime heartbeatTimeEnd;

    /**
     * 算法进程启动时间。
     */
    private LocalDateTime startTime;

    /**
     * 算法进程启动时间范围开始值。
     */
    private LocalDateTime startTimeStart;

    /**
     * 算法进程启动时间范围结束值。
     */
    private LocalDateTime startTimeEnd;

    /**
     * 算法执行完成时间。
     */
    private LocalDateTime completeTime;

    /**
     * 算法执行完成时间范围开始值。
     */
    private LocalDateTime completeTimeStart;

    /**
     * 算法执行完成时间范围结束值。
     */
    private LocalDateTime completeTimeEnd;

    /**
     * 单次执行最大持续秒数。
     */
    private Long timeoutSeconds;

    /**
     * 乐观锁版本号。
     */
    private Integer version;

    /**
     * 执行结果或异常说明。
     */
    private String errorMessage;
}
