package com.hk.workflow.core.enums;

/**
 * 流程设计节点类型。
 *
 * @author hk
 */
public enum WorkflowNodeType {
    /**
     * 发起节点。
     */
    START,
    /**
     * 审批节点。
     */
    APPROVAL,
    /**
     * 条件分支。
     */
    CONDITION,
    /**
     * 并行分支。
     */
    PARALLEL,
    /**
     * 会签节点。
     */
    COUNTERSIGN,
    /**
     * 抄送节点。
     */
    CC,
    /**
     * 结束节点。
     */
    END
}
