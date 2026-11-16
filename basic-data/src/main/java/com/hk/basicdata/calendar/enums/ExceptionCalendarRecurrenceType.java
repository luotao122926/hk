package com.hk.basicdata.calendar.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 异常日历与假日规则共用的日期模式。
 *
 * @author hk
 * @date 2026-11-11 12:30:00
 */
public enum ExceptionCalendarRecurrenceType implements BaseCodeEnum {

    /**
     * 指定日期。
     */
    ONCE("指定日期"),

    /**
     * 每周。
     */
    WEEKLY("每周"),

    /**
     * 每月。
     */
    MONTHLY("每月");

    /**
     * 中文名称。
     */
    private final String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    ExceptionCalendarRecurrenceType(String value) {
        this.value = value;
    }

    /**
     * 严格按稳定编码解析接口参数，禁止将数字或数字字符串当作枚举序号。
     *
     * @param code 日期模式编码，空值交由请求字段必填约束处理
     * @return 编码对应的日期模式，空值返回空
     * @throws IllegalArgumentException 编码不是有效日期模式时抛出
     */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ExceptionCalendarRecurrenceType fromCode(String code) {
        if (code == null) {
            return null;
        }
        try {
            return valueOf(code);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("日期模式不合法：" + code, exception);
        }
    }

    /**
     * 获取存储编码。
     *
     * @return 英文编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取中文名称。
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
        return String.class.getSimpleName();
    }
}
