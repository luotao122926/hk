package com.hk.basicdata.calendar.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 资源日历与异常日历共用的对象类型。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public enum CalendarObjectType implements BaseCodeEnum {

    /**
     * 资源池。
     */
    RESOURCE_POOL("资源池"),

    /**
     * 资源。
     */
    RESOURCE("资源");

    /**
     * 中文名称。
     */
    private final String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    CalendarObjectType(String value) {
        this.value = value;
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
