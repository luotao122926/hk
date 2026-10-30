package com.hk.job.admin.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 调度任务请求数据传输对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobInfoDTO extends BaseDTO {

    /**
     * 任务标识。
     */
    private Long id;

    /**
     * 创建时间查询条件。
     */
    private Date createTime;

    /**
     * 执行器组标识。
     */
    private Integer jobGroup = 0;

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
     * 子任务标识列表。
     */
    private String childJobId;

    /**
     * 调度状态。
     */
    private Integer triggerStatus = -1;

    /**
     * 查询偏移量。
     */
    private Integer offset = 0;

    /**
     * 查询条数。
     */
    private Integer pagesize = 10;

    /**
     * 执行器应用编码快照。
     */
    private String jobGroupAppname;

    /**
     * 执行器名称快照。
     */
    private String jobGroupName;

}
