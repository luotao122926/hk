package com.hk.basicdata.calendar.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 资源异常日历来源枚举。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
public enum ExceptionCalendarSourceType implements BaseCodeEnum {

    /**
     * 企业系统导入。
     */
    ENTERPRISE_IMPORT("ENTERPRISE_IMPORT", "企业系统导入"),

    /**
     * 标品维护。
     */
    STANDARD_MAINTENANCE("STANDARD_MAINTENANCE", "标品维护");

    /**
     * 存储编码。
     */
    private final String code;

    /**
     * 展示名称。
     */
    private final String value;

    /**
     * 创建来源枚举。
     *
     * @param code 存储编码
     * @param value 展示名称
     */
    ExceptionCalendarSourceType(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 获取存储编码。
     *
     * @return 存储编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取中文展示名称。
     *
     * @return 中文展示名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码值类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
