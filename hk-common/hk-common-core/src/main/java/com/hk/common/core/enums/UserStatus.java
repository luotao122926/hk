package com.hk.common.core.enums;

/**
 * 用户状态
 *
 * @author hk
 */
public enum UserStatus implements BaseCodeEnum {
    OK("0", "正常", "String"),
    DISABLE("1", "停用", "String"),
    DELETED("2", "删除", "String");

    private final String code;

    private final String value;

    private final String valueType;

    UserStatus(String code, String value, String valueType) {
        this.code = code;
        this.value = value;
        this.valueType = valueType;
    }

    @Override
    public String getCode() {
        return code;
    }

    public String getInfo() {
        return value;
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
