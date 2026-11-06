package com.hk.workflow.core.enums;

/**
 * 工作流字段基础数据类型。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public enum WorkflowDataType {
    /**
     * 自动识别。
     */
    AUTO,

    /**
     * 字符串。
     */
    STRING,

    /**
     * 数字。
     */
    NUMBER,

    /**
     * 布尔。
     */
    BOOLEAN,

    /**
     * 日期。
     */
    DATE,

    /**
     * 日期时间。
     */
    DATETIME,

    /**
     * 子对象。
     */
    OBJECT,

    /**
     * 子数据集。
     */
    DATASET
}

