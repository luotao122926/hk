package com.hk.mps.execution.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 订单行执行状态，枚举名称作为数据库稳定编码。
 *
 * @author hk
 * @date 2026-11-09 14:14:42
 */
public enum OrderExecutionStatus implements BaseCodeEnum {

    /**
     * 尚未开始生产。
     */
    NOT_STARTED("未开工"),

    /**
     * 正在生产。
     */
    IN_PRODUCTION("生产中"),

    /**
     * 已有部分数量完工。
     */
    PARTIALLY_COMPLETED("部分完工"),

    /**
     * 全部执行任务已完工。
     */
    COMPLETED("已完工"),

    /**
     * 执行暂时停止。
     */
    PAUSED("已暂停"),

    /**
     * 执行任务已取消。
     */
    CANCELLED("已取消");

    /**
     * 状态中文展示值。
     */
    private final String value;

    /**
     * 创建执行状态。
     *
     * @param value 中文展示值
     */
    OrderExecutionStatus(String value) {
        this.value = value;
    }

    /**
     * 获取稳定状态编码。
     *
     * @return 枚举名称
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取状态展示值。
     *
     * @return 中文状态名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
