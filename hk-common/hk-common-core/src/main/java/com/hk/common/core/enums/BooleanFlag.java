package com.hk.common.core.enums;

/**
 * 布尔标识枚举。
 *
 * @author hk
 * @date 2026-10-26 17:00:00
 */
public enum BooleanFlag implements BaseCodeEnum {

    /**
     * 是。
     */
    TRUE("true", "是"),

    /**
     * 否。
     */
    FALSE("false", "否");

    /**
     * 存储编码。
     */
    private final String code;

    /**
     * 展示名称。
     */
    private final String value;

    /**
     * 创建布尔标识。
     *
     * @param code  存储编码
     * @param value 展示名称
     */
    BooleanFlag(String code, String value) {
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
     * 获取展示名称。
     *
     * @return 展示名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码类型。
     *
     * @return 编码类型
     */
    @Override
    public String getValueType() {
        return "Boolean";
    }
}
