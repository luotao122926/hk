package com.hk.workflow.core.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 工作流标准事件类型。
 *
 * @author hk
 * @date 2026-11-03 12:00:00
 */
public enum WorkflowEventType implements BaseCodeEnum {
    /**
     * 流程已启动。
     */
    PROCESS_STARTED("流程已启动"),
    /**
     * 任务已完成。
     */
    TASK_COMPLETED("任务已完成"),
    /**
     * 流程已通过。
     */
    PROCESS_APPROVED("流程已通过"),
    /**
     * 流程已拒绝并结束。
     */
    PROCESS_REJECTED("流程已拒绝"),
    /**
     * 流程已退回。
     */
    PROCESS_RETURNED("流程已退回");

    /**
     * 事件中文名称。
     */
    private final String label;

    /**
     * 创建事件类型。
     *
     * @param label 事件中文名称
     */
    WorkflowEventType(String label) {
        this.label = label;
    }

    /**
     * 获取持久化及消息协议使用的事件编码。
     *
     * @return 事件编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取事件中文名称。
     *
     * @return 事件中文名称
     */
    @Override
    public String getValue() {
        return label;
    }

    /**
     * 获取事件编码的数据类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
