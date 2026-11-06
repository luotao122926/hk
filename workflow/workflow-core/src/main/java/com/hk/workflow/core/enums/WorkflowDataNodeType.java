package com.hk.workflow.core.enums;

/**
 * 工作流字段快照的数据树节点类型，名称用于接口及数据库存储。
 *
 * @author hk
 * @date 2026-10-13 16:28:43
 */
public enum WorkflowDataNodeType {

    /**
     * 基础字段，包含单值或多选值。
     */
    FIELD,

    /**
     * 包含子字段的对象容器。
     */
    OBJECT,

    /**
     * 包含多条明细行的子数据集容器。
     */
    DATASET,

    /**
     * 子数据集中的一条明细行。
     */
    ROW
}
