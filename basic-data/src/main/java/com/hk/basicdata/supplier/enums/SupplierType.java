package com.hk.basicdata.supplier.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 供应商业务类别。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
public enum SupplierType implements BaseCodeEnum {

    /**
     * 原材料供应商。
     */
    RAW_MATERIAL("原材料"),

    /**
     * 外协供应商。
     */
    OUTSOURCING("外协"),

    /**
     * 贸易供应商。
     */
    TRADING("贸易");

    /**
     * 中文名称。
     */
    private final String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    SupplierType(String value) {
        this.value = value;
    }

    /**
     * 获取存储编码。
     *
     * @return 英文编码
     */
    @Override
    public String getCode() {
        return name();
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
        return String.class.getSimpleName();
    }
}
