package com.hk.basicdata.inventory.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 供应来源单据类型。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public enum InTransitInventoryDocType implements BaseCodeEnum {

    /**
     * 采购。
     */
    PURCHASE("采购"),

    /**
     * 生产。
     */
    PRODUCTION("生产"),

    /**
     * 调拨。
     */
    TRANSFER("调拨");

    /**
     * 中文名称。
     */
    private final String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    InTransitInventoryDocType(String value) {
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


