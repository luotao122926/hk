package com.hk.workflow.domain.vo;

/**
 * 申请详情中的当前任务及办理人展示信息。
 *
 * @param taskId            任务标识
 * @param processInstanceId 流程实例标识
 * @param nodeCode          节点编码
 * @param assignee          办理人标识，用于任务分配
 * @param assigneeName      办理人用户账号，用于页面展示
 * @author hk
 * @date 2026-10-09 10:20:43
 */
public record WorkflowCurrentTaskVO(String taskId, String processInstanceId, String nodeCode,
                                    String assignee, String assigneeName) {
}
