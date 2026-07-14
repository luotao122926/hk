package com.hk.common.log.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 操作人类别
 *
 * @author hk
 */
public enum OperatorType implements BaseCodeEnum {
    /**
     * 其它
     */
    OTHER("0", "其它", "Integer"),

    /**
     * 后台用户
     */
    MANAGE("1", "后台用户", "Integer"),

    /**
     * 手机端用户
     */
    MOBILE("2", "手机端用户", "Integer");

    private final String code;

    private final String value;

    private final String valueType;

    OperatorType(String code, String value, String valueType) {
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
