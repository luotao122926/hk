package com.hk.common.core.enums;

/**
 * 物料类别枚举。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
public enum MaterialCategory implements BaseCodeEnum {

    /**
     * 成品。
     */
    FINISHED("FINISHED", "成品", "String"),

    /**
     * 半成品。
     */
    SEMI_FINISHED("SEMI_FINISHED", "半成品", "String"),

    /**
     * 原材料。
     */
    RAW_MATERIAL("RAW_MATERIAL", "原材料", "String");

    /**
     * 类别编码。
     */
    private final String code;

    /**
     * 类别名称。
     */
    private final String value;

    /**
     * 类别值类型。
     */
    private final String valueType;

    /**
     * 构造物料类别。
     *
     * @param code      类别编码
     * @param value     类别名称
     * @param valueType 类别值类型
     */
    MaterialCategory(String code, String value, String valueType) {
        this.code = code;
        this.value = value;
        this.valueType = valueType;
    }

    /**
     * 获取类别编码。
     *
     * @return 类别编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取类别名称。
     *
     * @return 类别名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取类别值类型。
     *
     * @return 类别值类型
     */
    @Override
    public String getValueType() {
        return valueType;
    }
}
