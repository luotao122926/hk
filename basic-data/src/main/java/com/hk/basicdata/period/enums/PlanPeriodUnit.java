package com.hk.basicdata.period.enums;

import com.hk.common.core.enums.BaseCodeEnum;

import java.time.LocalDate;

/**
 * 计划周期时长单位，周表示连续七天，月和年使用实际日历。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
public enum PlanPeriodUnit implements BaseCodeEnum {

    /**
     * 自然日。
     */
    DAY("日"),

    /**
     * 连续七个自然日。
     */
    WEEK("周"),

    /**
     * 日历月。
     */
    MONTH("月"),

    /**
     * 日历年。
     */
    YEAR("年");

    /**
     * 中文单位名称。
     */
    private final String value;

    /**
     * 创建时长单位。
     *
     * @param value 中文名称
     */
    PlanPeriodUnit(String value) {
        this.value = value;
    }

    /**
     * 在指定日期上增加时长，月末和闰日按目标月份末日处理。
     *
     * @param start 起始日期
     * @param duration 时长
     * @return 增加时长后的日期边界
     */
    public LocalDate addTo(LocalDate start, int duration) {
        return switch (this) {
            case DAY -> start.plusDays(duration);
            case WEEK -> start.plusWeeks(duration);
            case MONTH -> start.plusMonths(duration);
            case YEAR -> start.plusYears(duration);
        };
    }

    /**
     * 获取数据库稳定编码。
     *
     * @return 枚举名称
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取中文单位名称。
     *
     * @return 中文名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
