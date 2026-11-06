package com.hk.workflow.core.enums;

/**
 * 工作流申请状态。
 *
 * @author hk
 * @date 2026-10-09 17:00:00
 */
public enum WorkflowApplicationStatus {
    /**
     * 审批中。
     */
    APPROVING("审批中"),
    /**
     * 已退回，可继续流转。
     */
    RETURNED("已退回"),
    /**
     * 已通过。
     */
    APPROVED("已通过"),
    /**
     * 已拒绝并结束。
     */
    REJECTED("已拒绝");

    /**
     * 状态中文名称。
     */
    private final String label;

    /**
     * 创建工作流状态。
     *
     * @param label 状态中文名称
     */
    WorkflowApplicationStatus(String label) {
        this.label = label;
    }

    /**
     * 获取前端展示的中文名称。
     *
     * @return 状态中文名称
     */
    public String getValue() {
        return label;
    }

}
