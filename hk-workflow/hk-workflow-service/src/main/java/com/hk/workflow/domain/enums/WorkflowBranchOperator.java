package com.hk.workflow.domain.enums;

/**
 * 流程分支受控比较操作符。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public enum WorkflowBranchOperator {

    /**
     * 等于。
     */
    EQ,

    /**
     * 不等于。
     */
    NE,

    /**
     * 大于。
     */
    GT,

    /**
     * 大于等于。
     */
    GTE,

    /**
     * 小于。
     */
    LT,

    /**
     * 小于等于。
     */
    LTE,

    /**
     * 包含。
     */
    CONTAINS,

    /**
     * 不包含。
     */
    NOT_CONTAINS;
}
