package com.hk.job.admin.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度日志视图对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobLogVO {

    /**
     * 日志标识。
     */
    private Long id;

    /**
     * 执行器组标识。
     */
    private Integer jobGroup;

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
    private Integer jobId;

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
    private Integer executorFailRetryCount;

    /**
     * 调度触发时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date triggerTime;

    /**
     * 调度触发结果码。
     */
    private Integer triggerCode;

    /**
     * 调度触发信息。
     */
    private String triggerMsg;

    /**
     * 执行完成时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date handleTime;

    /**
     * 执行结果码。
     */
    private Integer handleCode;

    /**
     * 执行结果信息。
     */
    private String handleMsg;

    /**
     * 告警状态。
     */
    private Integer alarmStatus;

}
