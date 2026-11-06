package com.hk.job.admin.domain;

import com.hk.common.core.web.domain.BaseEntity;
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
public class JobLogReport extends BaseEntity {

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

}
