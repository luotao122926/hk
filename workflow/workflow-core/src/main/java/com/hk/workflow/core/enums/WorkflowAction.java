package com.hk.workflow.core.enums;

/**
 * 工作流任务和申请动作。
 *
 * @author hk
 */
public enum WorkflowAction {
    /**
     * 同意当前任务。
     */
    APPROVE,
    /**
     * 退回发起人修改。
     */
    RETURN_TO_STARTER,
    /**
     * 退回指定历史节点。
     */
    RETURN_TO_NODE,
    /**
     * 拒绝并退回。
     */
    REJECT_RETURN,
    /**
     * 拒绝并结束。
     */
    REJECT_END,
    /**
     * 转办任务。
     */
    TRANSFER,
    /**
     * 委派任务。
     */
    DELEGATE,
    /**
     * 完成委派。
     */
    RESOLVE_DELEGATION
}
