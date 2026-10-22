package com.hk.workflow.core.enums;

/**
 * 工作流下拉值的解析来源。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public enum WorkflowSourceType {
    /**
     * 普通值。
     */
    NONE,

    /**
     * 枚举。
     */
    ENUM,

    /**
     * 字典。
     */
    DICT,

    /**
     * 业务数据源。
     */
    BUSINESS
}

