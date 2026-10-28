package com.hk.job.admin.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度日志实体。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
@TableName("job_log")
public class JobLog {

    /**
     * 日志标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 执行器组标识。
     */
    private int jobGroup;

    /**
     * 执行器应用编码快照。
     */
    private String jobGroupAppname;

    /**
     * 执行器名称快照。
     */
    private String jobGroupName;

    /**
     * 任务标识。
     */
    private int jobId;

    /**
     * 任务名称快照。
     */
    private String jobName;

    /**
     * 本次执行的执行器地址。
     */
    private String executorAddress;

    /**
     * 执行器任务处理器名称。
     */
    private String executorHandler;

    /**
     * 执行器任务参数。
     */
    private String executorParam;

    /**
     * 执行器分片参数。
     */
    private String executorShardingParam;

    /**
     * 执行失败重试次数。
     */
    private int executorFailRetryCount;

    /**
     * 调度触发时间。
     */
    private Date triggerTime;

    /**
     * 调度触发结果码。
     */
    private int triggerCode;

    /**
     * 调度触发信息。
     */
    private String triggerMsg;

    /**
     * 执行完成时间。
     */
    private Date handleTime;

    /**
     * 执行结果码。
     */
    private int handleCode;

    /**
     * 执行结果信息。
     */
    private String handleMsg;

    /**
     * 告警状态。
     */
    private int alarmStatus;

}
