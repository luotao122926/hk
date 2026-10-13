package com.hk.workflow.constant;

/**
 * 工作流持久化约束、初始版本和事件协议值，与现有数据库定义保持一致。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public final class WorkflowPersistenceConstants {

    /**
     * 单次申请允许持久化的最大字段行数。
     */
    public static final int MAX_APPLICATION_DATA_ROWS = 10000;

    /**
     * 申请字段路径最大字符数，对应字段存储长度。
     */
    public static final int MAX_FIELD_PATH_LENGTH = 700;

    /**
     * 发件箱错误摘要最大字符数。
     */
    public static final int MAX_OUTBOX_ERROR_LENGTH = 2000;

    /**
     * 字段树根节点父标识。
     */
    public static final long ROOT_DATA_PARENT_ID = 0L;

    /**
     * 新业务记录的初始乐观锁版本。
     */
    public static final int INITIAL_OPTIMISTIC_VERSION = 0;

    /**
     * 首次申请轮次。
     */
    public static final int INITIAL_SUBMISSION_ROUND = 1;

    /**
     * 首次流程画布版本。
     */
    public static final int INITIAL_PROCESS_VERSION = 1;

    /**
     * 流程终态回调事件序号。
     */
    public static final long COMPLETION_EVENT_SEQUENCE = 1L;

    /**
     * 工作流回调事件协议版本。
     */
    public static final int EVENT_PROTOCOL_VERSION = 1;

    /**
     * 发件箱默认最大重试次数。
     */
    public static final int DEFAULT_MAX_RETRIES = 8;

    /**
     * 子数据集行节点类型。
     */
    public static final String DATA_NODE_ROW = "ROW";

    /**
     * 申请提交的操作日志动作。
     */
    public static final String SUBMIT_ACTION = "SUBMIT";

    /**
     * 操作日志结果中的申请状态字段。
     */
    public static final String RESULT_STATUS = "status";

    /**
     * 流程定义唯一编码数据库列。
     */
    public static final String DEFINITION_CODE_COLUMN = "definition_code";

    /**
     * 禁止实例化常量类。
     */
    private WorkflowPersistenceConstants() {
    }
}
