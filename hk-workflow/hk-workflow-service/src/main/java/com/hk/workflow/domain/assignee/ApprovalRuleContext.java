package com.hk.workflow.domain.assignee;

import java.util.List;
import java.util.Map;

/**
 * 审批人规则运行上下文。
 *
 * @param applicationId     申请标识
 * @param applicantId       发起人标识
 * @param applicantDeptId   发起人部门标识
 * @param formData          冻结表单数据
 * @param starterSelections 冻结发起人选人结果
 * @author hk
 */
public record ApprovalRuleContext(String applicationId, String applicantId, String applicantDeptId,
                                  Map<String, Object> formData,
                                  Map<String, List<String>> starterSelections) {
    /**
     * 冻结上下文集合。
     */
    public ApprovalRuleContext {
        formData = formData == null ? Map.of() : Map.copyOf(formData);
        starterSelections = starterSelections == null ? Map.of() : Map.copyOf(starterSelections);
    }
}
