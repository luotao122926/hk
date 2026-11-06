package com.hk.job.admin.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度任务视图对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobInfoVO {

    /**
     * 任务标识。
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
    private Integer executorTimeout;

    /**
     * 执行失败重试次数。
     */
    private Integer executorFailRetryCount;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date glueUpdatetime;

    /**
     * 子任务标识列表。
     */
    private String childJobId;

    /**
     * 调度状态。
     */
    private Integer triggerStatus;

    /**
     * 上次调度时间戳。
     */
    private Long triggerLastTime;

    /**
     * 下次调度时间戳。
     */
    private Long triggerNextTime;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 创建者。
     */
    private String createBy;

    /**
     * 更新者。
     */
    private String updateBy;

    /**
     * 数据状态编码。
     */
    private String status;

    /**
     * 标准实体备注。
     */
    private String remark;

}
