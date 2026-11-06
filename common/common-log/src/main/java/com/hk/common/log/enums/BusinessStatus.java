package com.hk.common.log.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 操作状态
 *
 * @author hk
 */
public enum BusinessStatus implements BaseCodeEnum {
    /**
     * 成功
     */
    SUCCESS("0", "成功", "Integer"),

    /**
     * 失败
     */
    FAIL("1", "失败", "Integer");

    private final String code;

    private final String value;

    private final String valueType;

    BusinessStatus(String code, String value, String valueType) {
        this.code = code;
        this.value = value;
        this.valueType = valueType;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public String getValueType() {
        return valueType;
    }
}
