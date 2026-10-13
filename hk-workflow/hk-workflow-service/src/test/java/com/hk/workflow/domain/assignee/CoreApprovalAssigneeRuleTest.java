package com.hk.workflow.domain.assignee;

import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.domain.WorkflowApplication;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 核心审批人规则测试。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
class CoreApprovalAssigneeRuleTest {

    private final OrganizationDirectoryPort directory = query -> query.userIds().stream()
            .map(value -> new OrganizationDirectoryPort.OrganizationUser(value, value, value, "10"))
            .toList();

    /**
     * 验证发起人选人使用发布 selectionKey 并校验人数。
     */
    @Test
    void shouldResolveFrozenStarterSelections() {
        CoreApprovalAssigneeRule rule = new CoreApprovalAssigneeRule(
                ApprovalRuleCode.STARTER_SELECTED, "发起人自选",
                Map.of("selectionKey", "string", "minCount", "integer", "maxCount", "integer"), directory);
        WorkflowApplication application = new WorkflowApplication();
        application.setId(100L);
        application.setApplicantId("1");
        application.setApplicantDeptId("10");
        Map<String, List<String>> selections = Map.of("purchase.reviewers", List.of("7", "8"));

        assertEquals(List.of("7", "8"), rule.resolve(application, Map.of(), selections,
                Map.of("selectionKey", "purchase.reviewers", "minCount", 1, "maxCount", 2)));
    }

    /**
     * 验证同部门规则不允许无角色和岗位范围。
     */
    @Test
    void shouldRejectUnboundedSameDepartmentRule() {
        CoreApprovalAssigneeRule rule = new CoreApprovalAssigneeRule(
                ApprovalRuleCode.SAME_DEPARTMENT_USERS, "同部门人员",
                Map.of("source", "string", "roleIds", "string[]", "postIds", "string[]"), directory);

        assertThrows(IllegalArgumentException.class,
                () -> rule.validateConfig(Map.of("source", "APPLICANT_DEPARTMENT")));
    }
}
