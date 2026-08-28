package com.hk.algorithm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.file.enums.FileStorageType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 算法执行日志实体。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Getter
@Setter
@TableName("algorithm_execution_log")
public class AlgorithmExecutionLog extends BaseEntity {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 执行日志主键。
     */
    @TableId(value = "execution_id", type = IdType.ASSIGN_ID)
    private Long executionId;

    /**
     * 本次执行选中的算法配置主键。
     */
    private Long configId;

    /**
     * 算法编码。
     */
    private String algorithmCode;
    /**
     * 业务类型。
     */
    private String businessType;

    /**
     * 算法输入类型。
     */
    private String inputType;

    /**
     * 本次执行使用的文件存储类型。
     */
    private FileStorageType fileStorageType;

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
     * 最近一次状态监控心跳时间。
     */
    private LocalDateTime heartbeatTime;

    /**
     * 算法进程启动时间。
     */
    private LocalDateTime startTime;

    /**
     * 算法执行完成时间。
     */
    private LocalDateTime completeTime;

    /**
     * 单次执行最大持续秒数。
     */
    private Long timeoutSeconds;
    /**
     * 最终执行归档文件标识。
     */
    private String archiveFileKey;
    /**
     * 执行结果或异常说明。
     */
    private String errorMessage;
}
