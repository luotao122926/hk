package com.hk.workflow.core.enums;

/**
 * 工作流标准事件类型。
 *
 * @author hk
 */
public enum WorkflowEventType {
    /**
     * 流程已启动。
     */
    PROCESS_STARTED,
    /**
     * 任务已完成。
     */
    TASK_COMPLETED,
    /**
     * 流程已通过。
     */
    PROCESS_APPROVED,
    /**
     * 流程已拒绝并结束。
     */
    PROCESS_REJECTED,
    /**
     * 流程已退回。
     */
    PROCESS_RETURNED
}
