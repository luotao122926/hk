package com.hk.workflow.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 当前用户任务中心的列表查询条件，用户标识由服务端设置。
 *
 * @author hk
 * @date 2026-10-09 12:00:00
 */
@Getter
@Setter
public class WorkflowTaskQueryDTO extends BaseQueryDTO {

    /**
     * 当前登录用户标识，由服务端覆盖客户端传值。
     */
    private String userId;

    /**
     * 引擎任务标识。
     */
    private String taskId;

    /**
     * 申请标识。
     */
    private Long applicationId;

    /**
     * 流程节点编码。
     */
    private String nodeCode;

    /**
     * 节点展示名称。
     */
    private String taskName;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 业务单据标识。
     */
    private String businessId;

    /**
     * 申请标题。
     */
    private String title;

    /**
     * 申请人名称。
     */
    private String applicantName;

    /**
     * 办理人标识。
     */
    private String assignee;

    /**
     * 任务开始时间。
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm", fallbackPatterns = {"yyyy-MM-dd", "yyyy-MM-dd HH:mm", "yyyy-MM-dd HH:mm:ss"})
    private Date startedAt;

    /**
     * 任务开始日期范围下界。
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startedAtStart;

    /**
     * 任务开始日期范围上界，包含当天。
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startedAtEnd;

    /**
     * 任务办理时间。
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm", fallbackPatterns = {"yyyy-MM-dd", "yyyy-MM-dd HH:mm", "yyyy-MM-dd HH:mm:ss"})
    private Date completedAt;

    /**
     * 任务办理日期范围下界。
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date completedAtStart;

    /**
     * 任务办理日期范围上界，包含当天。
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date completedAtEnd;

    /**
     * 申请版本号。
     */
    private Integer applicationVersion;
}
