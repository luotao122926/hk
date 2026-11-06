package com.hk.workflow.constant;

/**
 * 工作流引擎变量、表达式 Bean 和集成标识。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public final class WorkflowRuntimeConstants {

    /**
     * 引擎变量中的申请标识。
     */
    public static final String APPLICATION_ID = "applicationId";

    /**
     * 引擎变量中的业务类型。
     */
    public static final String BUSINESS_TYPE = "businessType";

    /**
     * 引擎变量中的申请人标识。
     */
    public static final String APPLICANT_ID = "applicantId";

    /**
     * 审批决策变量。
     */
    public static final String DECISION = "workflowDecision";

    /**
     * 会签当前审批人变量。
     */
    public static final String ASSIGNEE = "workflowAssignee";

    /**
     * 任务分配监听器 Bean 名称。
     */
    public static final String ASSIGNMENT_LISTENER_BEAN = "workflowTaskAssignmentListener";

    /**
     * 审批人解析服务 Bean 名称。
     */
    public static final String ASSIGNEE_RESOLVER_BEAN = "workflowAssigneeResolutionService";

    /**
     * 抄送任务 Bean 名称。
     */
    public static final String CC_DELEGATE_BEAN = "workflowCcTaskDelegate";

    /**
     * 分支条件计算器 Bean 名称。
     */
    public static final String CONDITION_RESOLVER_BEAN = "workflowBranchConditionResolver";

    /**
     * 流程扩展命名空间。
     */
    public static final String HK_NAMESPACE = "https://hk.com/schema/workflow";

    /**
     * 流程扩展命名空间前缀。
     */
    public static final String HK_PREFIX = "hk";

    /**
     * 业务回调服务名校验表达式。
     */
    public static final String SERVICE_NAME_PATTERN = "[a-z][a-z0-9-]{0,63}";

    /**
     * 自动生成的流程连线标识前缀。
     */
    public static final String SEQUENCE_FLOW_ID_PREFIX = "flow_";

    /**
     * 业务回调 Feign 客户端上下文前缀。
     */
    public static final String CALLBACK_CONTEXT_ID_PREFIX = "workflowCallback-";

    /**
     * 任意一人完成会签时的 Flowable 完成条件。
     */
    public static final String ANY_APPROVAL_COMPLETION_CONDITION = "${nrOfCompletedInstances > 0}";

    /**
     * 禁止实例化常量类。
     */
    private WorkflowRuntimeConstants() {
    }
}
