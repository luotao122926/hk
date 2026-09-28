package com.hk.workflow.domain.enums;

/**
 * 工作流设计版本状态。
 *
 * @author hk
 * @date 2026-09-28 10:49:13
 */
public enum WorkflowVersionStatus {

    /**
     * 可编辑的设计草稿。
     */
    DRAFT,

    /**
     * 已发布且可用于发起流程的版本。
     */
    PUBLISHED
}
