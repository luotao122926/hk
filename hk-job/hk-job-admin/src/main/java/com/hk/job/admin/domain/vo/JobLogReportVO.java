package com.hk.job.admin.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度日志报表视图对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobLogReportVO {

    /**
     * 报表标识。
     */
    private Integer id;

    /**
     * 统计日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date triggerDay;

    /**
     * 运行中日志数量。
     */
    private Integer runningCount;

    /**
     * 执行成功日志数量。
     */
    private Integer sucCount;

    /**
     * 执行失败日志数量。
     */
    private Integer failCount;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
