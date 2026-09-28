package com.hk.workflow.core.enums;

/**
 * 工作流申请状态。
 *
 * @author hk
 */
public enum WorkflowApplicationStatus {
    /**
     * 审批中。
     */
    APPROVING,
    /**
     * 已退回，可继续流转。
     */
    RETURNED,
    /**
     * 已通过。
     */
    APPROVED,
    /**
     * 已拒绝并结束。
     */
    REJECTED
}
