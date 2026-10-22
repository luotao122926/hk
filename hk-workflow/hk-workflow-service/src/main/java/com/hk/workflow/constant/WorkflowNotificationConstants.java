package com.hk.workflow.constant;

/**
 * 工作流站内及站外通知协议标识。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public final class WorkflowNotificationConstants {

    /**
     * 公共消息业务类型。
     */
    public static final String MESSAGE_BUSINESS_TYPE = "WORKFLOW_NOTIFICATION";

    /**
     * 站内通知通道。
     */
    public static final String IN_APP_CHANNEL = "IN_APP";

    /**
     * 系统通知来源类型。
     */
    public static final String SYSTEM_NOTICE_SOURCE_TYPE = "WORKFLOW";

    /**
     * 站外通知主题前缀。
     */
    public static final String TOPIC_PREFIX = "workflow.notification.";

    /**
     * 申请详情地址前缀。
     */
    public static final String DETAIL_URL_PREFIX = "/hk/workflow/applications/";

    /**
     * 任务创建通知类型。
     */
    public static final String TASK_CREATED = "TASK_CREATED";

    /**
     * 抄送通知类型。
     */
    public static final String CC = "CC";

    /**
     * 禁止实例化常量类。
     */
    private WorkflowNotificationConstants() {
    }
}
