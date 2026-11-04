package com.hk.basicdata.inventory.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 在途库存供应状态。
 *
 * @author hk
 * @date 2026-10-28 20:00:00
 */
public enum InTransitInventoryReceiptStatus implements BaseCodeEnum {

    /**
     * 待收货。
     */
    OPEN("待收货"),

    /**
     * 已收货。
     */
    RECEIVED("已收货"),

    /**
     * 已取消。
     */
    CANCELLED("已取消");

    /**
     * 中文名称。
     */
    private final String value;

    /**
     * 创建供应状态。
     *
     * @param value 中文名称
     */
    InTransitInventoryReceiptStatus(String value) {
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
     * 获取展示名称。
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
