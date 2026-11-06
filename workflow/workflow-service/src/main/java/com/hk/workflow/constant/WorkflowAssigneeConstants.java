package com.hk.workflow.constant;

/**
 * 工作流审批人规则参数及参数类型协议。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public final class WorkflowAssigneeConstants {

    /**
     * 指定用户集合。
     */
    public static final String USER_IDS = "userIds";

    /**
     * 角色集合。
     */
    public static final String ROLE_IDS = "roleIds";

    /**
     * 岗位集合。
     */
    public static final String POST_IDS = "postIds";

    /**
     * 部门筛选范围。
     */
    public static final String DEPARTMENT_SCOPE = "departmentScope";

    /**
     * 无审批人处理策略。
     */
    public static final String EMPTY_STRATEGY = "emptyStrategy";

    /**
     * 是否包含直属上级。
     */
    public static final String INCLUDE_DIRECT_MANAGER = "includeDirectManager";

    /**
     * 最少选人人数。
     */
    public static final String MIN_COUNT = "minCount";

    /**
     * 最多选人人数。
     */
    public static final String MAX_COUNT = "maxCount";

    /**
     * 部门负责人层级。
     */
    public static final String LEADER_LEVEL = "leaderLevel";

    /**
     * 上级层级。
     */
    public static final String LEVELS = "levels";

    /**
     * 发起人选人键。
     */
    public static final String SELECTION_KEY = "selectionKey";

    /**
     * 业务字段编码。
     */
    public static final String FIELD_KEY = "fieldKey";

    /**
     * 部门来源字段。
     */
    public static final String DEPARTMENT_FIELD_KEY = "departmentFieldKey";

    /**
     * 用户来源字段。
     */
    public static final String USER_FIELD_KEY = "userFieldKey";

    /**
     * 人员来源。
     */
    public static final String SOURCE = "source";

    /**
     * 申请人来源。
     */
    public static final String APPLICANT = "APPLICANT";

    /**
     * 申请人部门来源。
     */
    public static final String APPLICANT_DEPARTMENT = "APPLICANT_DEPARTMENT";

    /**
     * 无审批人时拒绝执行。
     */
    public static final String EMPTY_FAIL = "FAIL";

    /**
     * 字符串参数类型。
     */
    public static final String SCHEMA_STRING = "string";

    /**
     * 字符串集合参数类型。
     */
    public static final String SCHEMA_STRING_ARRAY = "string[]";

    /**
     * 整数参数类型。
     */
    public static final String SCHEMA_INTEGER = "integer";

    /**
     * 布尔参数类型。
     */
    public static final String SCHEMA_BOOLEAN = "boolean";

    /**
     * 禁止实例化常量类。
     */
    private WorkflowAssigneeConstants() {
    }
}
