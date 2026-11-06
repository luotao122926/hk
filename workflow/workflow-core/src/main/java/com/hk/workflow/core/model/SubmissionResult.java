package com.hk.workflow.core.model;

import com.hk.workflow.core.enums.WorkflowApplicationStatus;

/**
 * 工作流提交最终结果。
 *
 * @param applicationId     申请标识
 * @param processInstanceId 流程实例标识
 * @param status            申请状态
 * @param idempotentHit     是否命中已有提交
 * @author hk
 */
public record SubmissionResult(
        String applicationId,
        String processInstanceId,
        WorkflowApplicationStatus status,
        boolean idempotentHit) {
}
