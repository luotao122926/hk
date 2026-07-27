package com.hk.algorithm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 算法执行日志实体。
 *
 * @author hk
 * @date 2026-07-27 17:10:00
 */
@Getter
@Setter
@TableName("algorithm_execution_log")
public class AlgorithmExecutionLog extends BaseEntity {
    /**
     * 执行日志主键。
     */
    @TableId(value = "execution_id", type = IdType.ASSIGN_ID)
    private Long executionId;
    /**
     * 调用方提供的幂等请求标识。
     */
    private String requestId;
    /**
     * 算法编码。
     */
    private String algorithmCode;
    /**
     * 算法版本。
     */
    private String algorithmVersion;
    /**
     * 业务类型。
     */
    private String businessType;
    /**
     * 业务主键。
     */
    private String businessId;
    /**
     * 串行执行分组标识。
     */
    private String laneKey;
    /**
     * 串行分组内的排队顺序。
     */
    private Long queueSeq;
    /**
     * 执行生命周期状态。
     */
    private String executionStatus;
    /**
     * 算法状态文件返回的最终结果编码。
     */
    private String algorithmResultCode;
    /**
     * 算法状态文件返回的原始状态编码。
     */
    private String rawStatusCode;
    /**
     * 已处理的状态文件序号。
     */
    private Long lastStatusSequence;
    /**
     * 算法执行进度百分比。
     */
    private Integer progress;
    /**
     * 调用入口类型。
     */
    private String invocationMode;
    /**
     * 调度触发方式。
     */
    private String dispatchMode;
    /**
     * 完成事件发送方式列表。
     */
    private String completionModes;
    /**
     * Feign 完成回调配置编码。
     */
    private String callbackCode;
    /**
     * 是否在业务结果解析完成后写入系统提示消息。
     */
    private Boolean notifyEnabled;
    /**
     * 系统消息提示类型。
     */
    private String messagePromptType;
    /**
     * 本次领取任务的隔离令牌。
     */
    private String claimToken;
    /**
     * 执行节点标识。
     */
    private String workerId;
    /**
     * 算法进程标识。
     */
    private Long pid;
    /**
     * 当前占用的分布式容量槽主键。
     */
    private Long slotId;
    /**
     * 输入文件制品主键。
     */
    private Long inputArtifactId;
    /**
     * 输出文件制品主键。
     */
    private Long outputArtifactId;
    /**
     * 状态文件制品主键。
     */
    private Long statusArtifactId;
    /**
     * 运行日志文件制品主键。
     */
    private Long logArtifactId;
    /**
     * 状态文件本地工作路径。
     */
    private String statusLocalPath;
    /**
     * 输出文件本地工作路径。
     */
    private String outputLocalPath;
    /**
     * 运行日志本地工作路径。
     */
    private String logLocalPath;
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
     * 乐观锁版本号。
     */
    private Integer version;
    /**
     * 执行或制品保存异常说明。
     */
    private String errorMessage;
}
