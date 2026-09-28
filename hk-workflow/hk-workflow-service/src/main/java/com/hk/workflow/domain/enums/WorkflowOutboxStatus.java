package com.hk.workflow.domain.enums;

/**
 * 工作流回调发件箱状态。
 *
 * @author hk
 * @date 2026-09-28 00:00:00
 */
public enum WorkflowOutboxStatus {

    /**
     * 等待首次投递。
     */
    PENDING,

    /**
     * 正在投递或投递中断。
     */
    PROCESSING,

    /**
     * 投递失败且允许重试。
     */
    RETRY,

    /**
     * 投递失败且不再自动重试。
     */
    DEAD,

    /**
     * 回调已成功完成。
     */
    COMPLETED
}
