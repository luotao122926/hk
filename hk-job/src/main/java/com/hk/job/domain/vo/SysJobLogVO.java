package com.hk.job.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 定时任务日志视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class SysJobLogVO extends BaseVO {
    private static final long serialVersionUID = 1L;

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
     * 任务日志消息。
     */
    private String jobMessage;

    /**
     * 执行状态。
     */
    private String status;

    /**
     * 异常信息。
     */
    private String exceptionInfo;

    /**
     * 开始时间。
     */
    private Date startTime;

    /**
     * 结束时间。
     */
    private Date endTime;
}
