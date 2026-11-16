package com.hk.basicdata.material.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 物料供应途径枚举，使用两位英文编码存储。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
public enum SupplyMethodType implements BaseCodeEnum {

    /**
     * 制造。
     */
    MANUFACTURE("MK", "制造"),

    /**
     * 采购。
     */
    PURCHASE("PU", "采购"),

    /**
     * 调拨。
     */
    TRANSFER("TR", "调拨");

    /**
     * 存储编码。
     */
    private final String code;

    /**
     * 展示名称。
     */
    private final String value;

    /**
     * 创建供应类型。
     *
     * @param code 存储编码
     * @param value 展示名称
     */
    SupplyMethodType(String code, String value) {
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
     * 获取中文名称。
     *
     * @return 中文名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return "String";
    }
}

