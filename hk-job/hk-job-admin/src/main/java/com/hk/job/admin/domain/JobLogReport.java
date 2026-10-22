package com.hk.job.admin.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度日志报表实体。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
@TableName("job_log_report")
public class JobLogReport {

    /**
     * 报表标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 统计日期。
     */
    private Date triggerDay;

    /**
     * 运行中日志数量。
     */
    private int runningCount;

    /**
     * 执行成功日志数量。
     */
    private int sucCount;

    /**
     * 执行失败日志数量。
     */
    private int failCount;

    /**
     * 更新时间。
     */
    private Date updateTime;
}
