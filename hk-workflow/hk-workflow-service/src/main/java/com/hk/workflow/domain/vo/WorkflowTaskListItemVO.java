package com.hk.workflow.domain.vo;

import java.util.Date;

/**
 * 工作流任务中心列表项。
 *
 * @param taskId             任务标识
 * @param applicationId      申请标识
 * @param nodeCode           节点编码
 * @param taskName           任务名称
 * @param businessType       业务类型
 * @param businessId         业务标识
 * @param title              申请标题
 * @param applicantName      申请人名称
 * @param status             申请状态
 * @param assignee           办理人标识
 * @param assigneeName       办理人用户名
 * @param startedAt          任务开始时间
 * @param completedAt        任务完成时间
 * @param applicationVersion 申请版本
 * @author hk
 * @date 2026-10-09 12:00:00
 */
public record WorkflowTaskListItemVO(String taskId, String applicationId, String nodeCode, String taskName,
                                     String businessType, String businessId, String title, String applicantName,
                                     String status, String assignee, String assigneeName, Date startedAt,
                                     Date completedAt,
                                     Integer applicationVersion) {
}
