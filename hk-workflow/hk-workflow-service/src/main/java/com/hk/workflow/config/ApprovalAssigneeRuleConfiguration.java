package com.hk.workflow.config;

import com.hk.workflow.constant.WorkflowAssigneeConstants;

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
 * @date 2026-10-13 15:18:19
 */
@Configuration
public class ApprovalAssigneeRuleConfiguration {
    /**
     * 创建内置审批人规则实现。
     *
     * @param code      规则编码
     * @param name      显示名称
     * @param schema    参数类型协议
     * @param directory 组织目录端口
     * @return 内置规则实现
     */
    private static ApprovalAssigneeRule rule(ApprovalRuleCode code, String name, Map<String, Object> schema,
                                             OrganizationDirectoryPort directory) {
        return new CoreApprovalAssigneeRule(code, name, schema, directory);
    }

    /**
     * 创建并注册指定人员规则。
     *
     * @param directory 组织目录
     * @return 指定人员规则
     */
    @Bean
    public ApprovalAssigneeRule specifiedUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.SPECIFIED_USERS, "指定人员", Map.of(WorkflowAssigneeConstants.USER_IDS, WorkflowAssigneeConstants.SCHEMA_STRING_ARRAY), directory);
    }

    /**
     * 创建并注册指定角色规则。
     *
     * @param directory 组织目录
     * @return 指定角色规则
     */
    @Bean
    public ApprovalAssigneeRule roleUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.ROLE_USERS, "指定角色", Map.of(WorkflowAssigneeConstants.ROLE_IDS, WorkflowAssigneeConstants.SCHEMA_STRING_ARRAY, WorkflowAssigneeConstants.DEPARTMENT_SCOPE, WorkflowAssigneeConstants.SCHEMA_STRING), directory);
    }

    /**
     * 创建并注册指定岗位规则。
     *
     * @param directory 组织目录
     * @return 指定岗位规则
     */
    @Bean
    public ApprovalAssigneeRule postUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.POST_USERS, "指定岗位", Map.of(WorkflowAssigneeConstants.POST_IDS, WorkflowAssigneeConstants.SCHEMA_STRING_ARRAY, WorkflowAssigneeConstants.DEPARTMENT_SCOPE, WorkflowAssigneeConstants.SCHEMA_STRING), directory);
    }

    /**
     * 创建并注册同部门人员规则。
     *
     * @param directory 组织目录
     * @return 同部门人员规则
     */
    @Bean
    public ApprovalAssigneeRule sameDepartmentUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.SAME_DEPARTMENT_USERS, "同部门人员", Map.of(WorkflowAssigneeConstants.SOURCE, WorkflowAssigneeConstants.SCHEMA_STRING, WorkflowAssigneeConstants.ROLE_IDS, WorkflowAssigneeConstants.SCHEMA_STRING_ARRAY, WorkflowAssigneeConstants.POST_IDS, WorkflowAssigneeConstants.SCHEMA_STRING_ARRAY), directory);
    }

    /**
     * 创建并注册部门负责人规则。
     *
     * @param directory 组织目录
     * @return 部门负责人规则
     */
    @Bean
    public ApprovalAssigneeRule departmentLeaderRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.DEPARTMENT_LEADER, "部门负责人", Map.of(WorkflowAssigneeConstants.SOURCE, WorkflowAssigneeConstants.SCHEMA_STRING, WorkflowAssigneeConstants.LEADER_LEVEL, WorkflowAssigneeConstants.SCHEMA_INTEGER), directory);
    }

    /**
     * 创建并注册直接上级规则。
     *
     * @param directory 组织目录
     * @return 直接上级规则
     */
    @Bean
    public ApprovalAssigneeRule directManagerRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.DIRECT_MANAGER, "直接上级", Map.of(WorkflowAssigneeConstants.SOURCE, WorkflowAssigneeConstants.SCHEMA_STRING, WorkflowAssigneeConstants.EMPTY_STRATEGY, WorkflowAssigneeConstants.SCHEMA_STRING), directory);
    }

    /**
     * 创建并注册多级上级规则。
     *
     * @param directory 组织目录
     * @return 多级上级规则
     */
    @Bean
    public ApprovalAssigneeRule multiLevelManagerRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.MULTI_LEVEL_MANAGER, "多级上级", Map.of(WorkflowAssigneeConstants.LEVELS, WorkflowAssigneeConstants.SCHEMA_INTEGER, WorkflowAssigneeConstants.INCLUDE_DIRECT_MANAGER, WorkflowAssigneeConstants.SCHEMA_BOOLEAN), directory);
    }

    /**
     * 创建并注册发起人自选规则。
     *
     * @param directory 组织目录
     * @return 发起人自选规则
     */
    @Bean
    public ApprovalAssigneeRule starterSelectedRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.STARTER_SELECTED, "发起人自选", Map.of(WorkflowAssigneeConstants.SELECTION_KEY, WorkflowAssigneeConstants.SCHEMA_STRING, WorkflowAssigneeConstants.MIN_COUNT, WorkflowAssigneeConstants.SCHEMA_INTEGER, WorkflowAssigneeConstants.MAX_COUNT, WorkflowAssigneeConstants.SCHEMA_INTEGER), directory);
    }

    /**
     * 创建并注册表单字段人员规则。
     *
     * @param directory 组织目录
     * @return 表单字段人员规则
     */
    @Bean
    public ApprovalAssigneeRule formFieldUsersRule(OrganizationDirectoryPort directory) {
        return rule(ApprovalRuleCode.FORM_FIELD_USERS, "表单字段人员", Map.of(WorkflowAssigneeConstants.FIELD_KEY, WorkflowAssigneeConstants.SCHEMA_STRING), directory);
    }
}
