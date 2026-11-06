package com.hk.job.admin.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度日志查询数据传输对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobLogDTO extends BaseQueryDTO {

    /**
     * 执行器组标识。
     */
    private Integer jobGroup = 0;

    /**
     * 任务标识。
     */
    private Integer jobId = 0;

    /**
     * 日志状态。
     */
    private Integer logStatus = 0;

    /**
     * 前端传入的调度时间范围。
     */
    private String filterTime;

    /**
     * 调度开始时间。
     */
    private Date triggerTimeStart;

    /**
     * 调度结束时间。
     */
    private Date triggerTimeEnd;

    /**
     * 查询偏移量。
     */
    private Integer offset = 0;

    /**
     * 查询条数。
     */
    private Integer pagesize = 10;

    /**
     * 任务名称快照。
     */
    private String jobName;

    /**
     * 执行器应用编码快照。
     */
    private String jobGroupAppname;

    /**
     * 执行器名称快照。
     */
    private String jobGroupName;

}
