package com.hk.workflow.config;

import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.domain.assignee.ApprovalAssigneeRule;
import com.hk.workflow.domain.assignee.CoreApprovalAssigneeRule;
import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * 工作流核心审批人规则配置。
 *
 * @author hk
 */
@Configuration
public class ApprovalAssigneeRuleConfiguration {
    /**
     * @param directory 组织目录 @return 指定人员规则
     */
    @Bean
    public ApprovalAssigneeRule specifiedUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.SPECIFIED_USERS, "指定人员", Map.of("userIds", "string[]"), directory);
    }

    /**
     * @param directory 组织目录 @return 指定角色规则
     */
    @Bean
    public ApprovalAssigneeRule roleUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.ROLE_USERS, "指定角色", Map.of("roleIds", "string[]", "departmentScope", "string"), directory);
    }

    /**
     * @param directory 组织目录 @return 指定岗位规则
     */
    @Bean
    public ApprovalAssigneeRule postUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.POST_USERS, "指定岗位", Map.of("postIds", "string[]", "departmentScope", "string"), directory);
    }

    /**
     * @param directory 组织目录 @return 同部门人员规则
     */
    @Bean
    public ApprovalAssigneeRule sameDepartmentUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.SAME_DEPARTMENT_USERS, "同部门人员", Map.of("source", "string", "roleIds", "string[]", "postIds", "string[]"), directory);
    }

    /**
     * @param directory 组织目录 @return 部门负责人规则
     */
    @Bean
    public ApprovalAssigneeRule departmentLeaderRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.DEPARTMENT_LEADER, "部门负责人", Map.of("source", "string", "leaderLevel", "integer"), directory);
    }

    /**
     * @param directory 组织目录 @return 直接上级规则
     */
    @Bean
    public ApprovalAssigneeRule directManagerRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.DIRECT_MANAGER, "直接上级", Map.of("source", "string", "emptyStrategy", "string"), directory);
    }

    /**
     * @param directory 组织目录 @return 多级上级规则
     */
    @Bean
    public ApprovalAssigneeRule multiLevelManagerRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.MULTI_LEVEL_MANAGER, "多级上级", Map.of("levels", "integer", "includeDirectManager", "boolean"), directory);
    }

    /**
     * @param directory 组织目录 @return 发起人自选规则
     */
    @Bean
    public ApprovalAssigneeRule starterSelectedRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.STARTER_SELECTED, "发起人自选", Map.of("selectionKey", "string", "minCount", "integer", "maxCount", "integer"), directory);
    }

    /**
     * @param directory 组织目录 @return 表单字段人员规则
     */
    @Bean
    public ApprovalAssigneeRule formFieldUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.FORM_FIELD_USERS, "表单字段人员", Map.of("fieldKey", "string"), directory);
    }

    private static ApprovalAssigneeRule rule(ApprovalRuleCode code, String name, Map<String, Object> schema,
                                             OrganizationDirectoryPort directory) {
        return new CoreApprovalAssigneeRule(code, name, schema, directory);
    }
}
