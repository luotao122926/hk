package com.hk.job.core.constant;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 执行器阻塞策略枚举。
 *
 * @author hk
 * @date 2026-09-17 17:18:50
 */
public enum ExecutorBlockStrategyEnum implements BaseCodeEnum {

    /**
     * 单机串行执行。
     */
    SERIAL_EXECUTION("Serial execution"),

    /**
     * 丢弃后续调度。
     */
    DISCARD_LATER("Discard Later"),

    /**
     * 覆盖之前调度。
     */
    COVER_EARLY("Cover Early");

    /**
     * 阻塞策略显示名称。
     */
    private String title;

    /**
     * 创建执行器阻塞策略。
     *
     * @param title 阻塞策略显示名称
     */
    ExecutorBlockStrategyEnum(String title) {
        this.title = title;
    }

    /**
     * 设置本地化后的显示名称。
     *
     * @param title 阻塞策略显示名称
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取阻塞策略显示名称。
     *
     * @return 阻塞策略显示名称
     */
    public String getTitle() {
        return title;
    }

    /**
     * 根据编码匹配阻塞策略。
     *
     * @param name        阻塞策略编码
     * @param defaultItem 默认阻塞策略
     * @return 匹配的阻塞策略
     */
    public static ExecutorBlockStrategyEnum match(String name, ExecutorBlockStrategyEnum defaultItem) {
        if (name != null) {
            for (ExecutorBlockStrategyEnum item : ExecutorBlockStrategyEnum.values()) {
                if (item.name().equals(name)) {
                    return item;
                }
            }
        }
        return defaultItem;
    }

    /**
     * 获取阻塞策略编码。
     *
     * @return 阻塞策略编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取阻塞策略显示名称。
     *
     * @return 阻塞策略显示名称
     */
    @Override
    public String getValue() {
        return getTitle();
    }

    /**
     * 获取枚举值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
