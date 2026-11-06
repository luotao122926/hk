package com.hk.workflow.domain.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 工作流回调发件箱状态。
 *
 * @author hk
 * @date 2026-09-28 00:00:00
 */
public enum WorkflowOutboxStatus implements BaseCodeEnum {

    /**
     * 等待首次投递。
     */
    PENDING("待投递"),

    /**
     * 正在投递或投递中断。
     */
    PROCESSING("处理中"),

    /**
     * 投递失败且允许重试。
     */
    RETRY("重试中"),

    /**
     * 投递失败且不再自动重试。
     */
    DEAD("死信"),

    /**
     * 回调已成功完成。
     */
    COMPLETED("已完成");

    /**
     * 状态中文名称。
     */
    private final String label;

    /**
     * 创建工作流状态。
     *
     * @param label 状态中文名称
     */
    WorkflowOutboxStatus(String label) {
        this.label = label;
    }

    /**
     * 获取持久化使用的状态编码。
     *
     * @return 状态编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取前端展示的中文名称。
     *
     * @return 状态中文名称
     */
    @Override
    public String getValue() {
        return label;
    }

    /**
     * 获取状态编码的数据类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
