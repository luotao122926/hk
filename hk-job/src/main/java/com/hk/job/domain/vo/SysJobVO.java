package com.hk.job.domain.vo;

import com.hk.common.core.constant.ScheduleConstants;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 定时任务视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class SysJobVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    /**
     * 任务序号
     */
    private Long jobId;

    /**
     * 任务名称
     */
    private String jobName;

    /**
     * 任务组名
     */
    private String jobGroup;

    /**
     * 调用目标字符串
     */
    private String invokeTarget;

    /**
     * 执行表达式
     */
    private String cronExpression;

    /**
     * 计划策略
     */
    private String misfirePolicy = ScheduleConstants.MISFIRE_DEFAULT;

    /**
     * 并发执行
     */
    private String concurrent;

    /**
     * 任务状态
     */
    private String status;
}
