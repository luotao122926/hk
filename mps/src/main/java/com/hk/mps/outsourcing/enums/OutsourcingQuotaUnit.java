package com.hk.mps.outsourcing.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 外协限额计量单位。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
public enum OutsourcingQuotaUnit implements BaseCodeEnum {

    /**
     * 件。
     */
    PIECE("件"),

    /**
     * 个。
     */
    UNIT("个"),

    /**
     * 套。
     */
    SET("套"),

    /**
     * 台。
     */
    MACHINE("台"),

    /**
     * 千克。
     */
    KILOGRAM("千克"),

    /**
     * 吨。
     */
    TON("吨"),

    /**
     * 米。
     */
    METER("米"),

    /**
     * 平方米。
     */
    SQUARE_METER("平方米"),

    /**
     * 立方米。
     */
    CUBIC_METER("立方米"),

    /**
     * 升。
     */
    LITER("升");

    /**
     * 单位中文展示值。
     */
    private final String value;

    /**
     * 创建单位。
     *
     * @param value 中文展示值
     */
    OutsourcingQuotaUnit(String value) {
        this.value = value;
    }

    /**
     * 获取稳定单位编码。
     *
     * @return 枚举名称
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取单位展示值。
     *
     * @return 中文单位名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码值单位。
     *
     * @return 字符串单位名称
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
