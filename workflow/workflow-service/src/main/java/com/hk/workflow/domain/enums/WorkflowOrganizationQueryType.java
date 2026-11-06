package com.hk.workflow.domain.enums;

/**
 * 工作流调用组织目录时使用的查询类型。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public enum WorkflowOrganizationQueryType {

    /**
     * 按用户标识查询。
     */
    USERS,

    /**
     * 按角色查询用户。
     */
    ROLE_USERS,

    /**
     * 按岗位查询用户。
     */
    POST_USERS,

    /**
     * 按部门查询用户。
     */
    DEPARTMENT_USERS,

    /**
     * 查询部门负责人。
     */
    DEPARTMENT_LEADERS,

    /**
     * 查询上级用户。
     */
    MANAGERS;
}
