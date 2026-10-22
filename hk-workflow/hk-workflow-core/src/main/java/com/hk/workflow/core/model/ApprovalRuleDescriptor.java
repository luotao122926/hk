package com.hk.workflow.core.model;

import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.core.enums.WorkflowNodeType;

import java.util.Map;
import java.util.Set;

/**
 * 审批人规则设计器描述。
 *
 * @param code            稳定规则编码
 * @param name            展示名称
 * @param supportedNodes  支持的节点类型
 * @param parameterSchema 参数结构定义
 * @author hk
 */
public record ApprovalRuleDescriptor(
        ApprovalRuleCode code,
        String name,
        Set<WorkflowNodeType> supportedNodes,
        Map<String, Object> parameterSchema) {

    /**
     * 发布规则描述集合。
     */
    public ApprovalRuleDescriptor {
        supportedNodes = supportedNodes == null ? Set.of() : Set.copyOf(supportedNodes);
        parameterSchema = parameterSchema == null ? Map.of() : Map.copyOf(parameterSchema);
    }
}
