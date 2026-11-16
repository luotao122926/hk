package com.hk.common.core.enums;

/**
 * 全项目通用启停状态枚举，不用于删除标识和业务运行状态。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
public enum CommonStatus implements BaseCodeEnum {

    /**
     * 启用状态。
     */
    ENABLED("0", "启用", "String"),

    /**
     * 停用状态。
     */
    DISABLED("1", "停用", "String");

    /**
     * 状态编码。
     */
    private final String code;

    /**
     * 状态名称。
     */
    private final String value;

    /**
     * 状态值类型。
     */
    private final String valueType;

    /**
     * 构造基础数据状态。
     *
     * @param code      状态编码
     * @param value     状态名称
     * @param valueType 状态值类型
     */
    CommonStatus(String code, String value, String valueType) {
        this.code = code;
        this.value = value;
        this.valueType = valueType;
    }

    /**
     * 获取状态编码。
     *
     * @return 状态编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取状态名称。
     *
     * @return 状态名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取状态值类型。
     *
     * @return 状态值类型
     */
    @Override
    public String getValueType() {
        return valueType;
    }
}
