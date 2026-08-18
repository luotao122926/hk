package com.hk.job.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.constant.ScheduleConstants;
import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 定时任务数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class SysJobDTO extends BaseDTO {
    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 任务标识。
     */
    private Long jobId;

    /**
     * 任务名称。
     */
    private String jobName;

    /**
     * 任务组名。
     */
    private String jobGroup;

    /**
     * 调用目标字符串。
     */
    private String invokeTarget;

    /**
     * Cron 执行表达式。
     */
    private String cronExpression;

    /**
     * 计划执行策略。
     */
    private String misfirePolicy = ScheduleConstants.MISFIRE_DEFAULT;

    /**
     * 是否允许并发执行。
     */
    private String concurrent;

}
