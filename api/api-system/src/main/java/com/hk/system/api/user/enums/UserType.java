package com.hk.system.api.user.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 用户类型枚举。
 *
 * @author hk
 * @date 2026-09-11 00:00:00
 */
public enum UserType implements BaseCodeEnum {

    /**
     * 系统管理平台用户。
     */
    SYSTEM("00", "系统平台", "String"),

    /**
     * 业务平台用户。
     */
    BUSINESS("01", "业务平台", "String");

    /**
     * 用户类型编码。
     */
    private final String code;

    /**
     * 用户类型名称。
     */
    private final String value;

    /**
     * 用户类型值类型。
     */
    private final String valueType;

    /**
     * 构造用户类型枚举。
     *
     * @param code      用户类型编码
     * @param value     用户类型名称
     * @param valueType 用户类型值类型
     */
    UserType(String code, String value, String valueType) {
        this.code = code;
        this.value = value;
        this.valueType = valueType;
    }

    /**
     * 获取用户类型编码。
     *
     * @return 用户类型编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取用户类型名称。
     *
     * @return 用户类型名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取用户类型值类型。
     *
     * @return 用户类型值类型
     */
    @Override
    public String getValueType() {
        return valueType;
    }
}
