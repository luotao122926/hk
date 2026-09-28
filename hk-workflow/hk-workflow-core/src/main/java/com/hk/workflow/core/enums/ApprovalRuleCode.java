package com.hk.workflow.core.enums;

/**
 * 核心审批人规则稳定编码。
 *
 * @author hk
 */
public enum ApprovalRuleCode {
    /**
     * 指定人员。
     */
    SPECIFIED_USERS,
    /**
     * 指定角色人员。
     */
    ROLE_USERS,
    /**
     * 指定岗位人员。
     */
    POST_USERS,
    /**
     * 同部门人员。
     */
    SAME_DEPARTMENT_USERS,
    /**
     * 部门负责人。
     */
    DEPARTMENT_LEADER,
    /**
     * 直接上级。
     */
    DIRECT_MANAGER,
    /**
     * 多级上级。
     */
    MULTI_LEVEL_MANAGER,
    /**
     * 发起人自选。
     */
    STARTER_SELECTED,
    /**
     * 表单字段人员。
     */
    FORM_FIELD_USERS
}
