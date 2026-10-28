package com.hk.job.admin.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度任务实体。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
@TableName("job_info")
public class JobInfo {

    /**
     * 任务标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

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
     * 任务名称。
     */
    private String name;

    /**
     * 任务负责人。
     */
    private String author;

    /**
     * 告警邮件地址。
     */
    private String alarmEmail;

    /**
     * 调度类型。
     */
    private String scheduleType;

    /**
     * 调度配置。
     */
    private String scheduleConf;

    /**
     * 调度过期策略。
     */
    private String misfireStrategy;

    /**
     * 执行器路由策略。
     */
    private String executorRouteStrategy;

    /**
     * 执行器任务处理器名称。
     */
    private String executorHandler;

    /**
     * 执行器任务参数。
     */
    private String executorParam;

    /**
     * 执行器阻塞处理策略。
     */
    private String executorBlockStrategy;

    /**
     * 执行超时时间，单位为秒。
     */
    private int executorTimeout;

    /**
     * 执行失败重试次数。
     */
    private int executorFailRetryCount;

    /**
     * GLUE 类型。
     */
    private String glueType;

    /**
     * GLUE 源代码。
     */
    private String glueSource;

    /**
     * GLUE 备注。
     */
    private String glueRemark;

    /**
     * GLUE 更新时间。
     */
    @TableField("glue_updatetime")
    private Date glueUpdatetime;

    /**
     * 子任务标识列表，多个标识使用逗号分隔。
     */
    @TableField("child_jobid")
    private String childJobId;

    /**
     * 调度状态，0 表示停止，1 表示运行。
     */
    private int triggerStatus;

    /**
     * 上次调度时间戳。
     */
    private long triggerLastTime;

    /**
     * 下次调度时间戳。
     */
    private long triggerNextTime;

    /**
     * 创建时间。
     */
    private Date addTime;

    /**
     * 更新时间。
     */
    private Date updateTime;

}
