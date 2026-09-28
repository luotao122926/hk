package com.hk.workflow.domain.assignee;

import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.core.model.ApprovalRuleDescriptor;

import java.util.List;
import java.util.Map;

/**
 * 工作流服务内部核心审批人规则。
 *
 * @author hk
 */
public interface ApprovalAssigneeRule {
    /**
     * @return 稳定规则编码
     */
    ApprovalRuleCode code();

    /**
     * @return 设计器规则描述
     */
    ApprovalRuleDescriptor descriptor();

    /**
     * @param parameters 规则参数
     */
    void validateConfig(Map<String, Object> parameters);

    /**
     * @param context 运行上下文
     * @param parameters 规则参数
     * @return 审批人标识列表
     */
    List<String> resolve(ApprovalRuleContext context, Map<String, Object> parameters);
}
