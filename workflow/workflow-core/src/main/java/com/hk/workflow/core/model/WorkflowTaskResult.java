package com.hk.workflow.core.model;

import com.hk.workflow.core.enums.WorkflowApplicationStatus;

/**
 * 工作流任务动作最终结果。
 *
 * @param applicationId 申请标识
 * @param taskId        已处理任务标识
 * @param status        申请状态
 * @param version       最新申请版本
 * @param idempotentHit 是否命中已有动作
 * @author hk
 */
public record WorkflowTaskResult(
        String applicationId,
        String taskId,
        WorkflowApplicationStatus status,
        int version,
        boolean idempotentHit) {
}
