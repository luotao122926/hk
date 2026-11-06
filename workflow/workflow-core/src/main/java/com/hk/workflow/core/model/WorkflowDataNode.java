package com.hk.workflow.core.model;

import java.util.List;

/**
 * 一个字段或子数据容器的提交及详情快照。
 *
 * @param field        字段定义快照
 * @param nodeType     FIELD、OBJECT、DATASET 或 ROW
 * @param storageValue 实际业务值
 * @param displayValue 显示值快照
 * @param children     子对象字段或明细行
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public record WorkflowDataNode(WorkflowFieldDefinition field, String nodeType, Object storageValue,
                               Object displayValue, List<WorkflowDataNode> children) {

    /**
     * 发布子节点集合。
     */
    public WorkflowDataNode {
        children = children == null ? List.of() : List.copyOf(children);
    }
}

