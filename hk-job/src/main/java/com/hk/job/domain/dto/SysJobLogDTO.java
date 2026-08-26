package com.hk.job.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 定时任务日志数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class SysJobLogDTO extends BaseDTO {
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
     * 任务日志标识。
     */
    private Long jobLogId;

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
     * 任务执行消息。
     */
    private String jobMessage;

    /**
     * 异常信息。
     */
    private String exceptionInfo;

    /**
     * 任务开始时间。
     */
    private Date startTime;

    /**
     * 任务开始时间范围开始值。
     */
    private Date startTimeStart;

    /**
     * 任务开始时间范围结束值。
     */
    private Date startTimeEnd;

    /**
     * 任务结束时间。
     */
    private Date endTime;

    /**
     * 任务结束时间范围开始值。
     */
    private Date endTimeStart;

    /**
     * 任务结束时间范围结束值。
     */
    private Date endTimeEnd;
}
