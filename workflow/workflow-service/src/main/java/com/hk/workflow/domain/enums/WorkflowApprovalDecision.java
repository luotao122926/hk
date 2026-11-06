package com.hk.workflow.domain.enums;

/**
 * Flowable 审批决策值，独立于任务动作及申请状态。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public enum WorkflowApprovalDecision {

    /**
     * 同意当前任务。
     */
    APPROVE,

    /**
     * 拒绝并结束当前任务。
     */
    REJECT;
}
