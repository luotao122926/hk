package com.hk.system.api.user.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 用户性别枚举。
 *
 * @author hk
 * @date 2026-08-20 14:36:20
 */
public enum UserSex implements BaseCodeEnum {

    /**
     * 男性。
     */
    MALE("0", "男", "String"),

    /**
     * 女性。
     */
    FEMALE("1", "女", "String"),

    /**
     * 未知性别。
     */
    UNKNOWN("2", "未知", "String");

    /**
     * 性别编码。
     */
    private final String code;

    /**
     * 性别名称。
     */
    private final String value;

    /**
     * 性别值类型。
     */
    private final String valueType;

    /**
     * 构造用户性别。
     *
     * @param code      性别编码
     * @param value     性别名称
     * @param valueType 性别值类型
     */
    UserSex(String code, String value, String valueType) {
        this.code = code;
        this.value = value;
        this.valueType = valueType;
    }

    /**
     * 获取性别编码。
     *
     * @return 性别编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取性别名称。
     *
     * @return 性别名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取性别值类型。
     *
     * @return 性别值类型
     */
    @Override
    public String getValueType() {
        return valueType;
    }
}
