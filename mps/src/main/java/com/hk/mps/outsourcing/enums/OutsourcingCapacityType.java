package com.hk.mps.outsourcing.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 外协产能类型。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
public enum OutsourcingCapacityType implements BaseCodeEnum {

    /**
     * 按每日数量限制供给。
     */
    FINITE("有限产能"),

    /**
     * 不限制每日数量。
     */
    INFINITE("无限产能");

    /**
     * 类型中文展示值。
     */
    private final String value;

    /**
     * 创建类型。
     *
     * @param value 中文展示值
     */
    OutsourcingCapacityType(String value) {
        this.value = value;
    }

    /**
     * 获取稳定类型编码。
     *
     * @return 枚举名称
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取类型展示值。
     *
     * @return 中文类型名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
