package com.hk.basicdata.inventory.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 库存类型，统一页面选项、接口校验及 Excel 导入导出的取值。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
public enum InventoryType implements BaseCodeEnum {

    /**
     * 良品库存。
     */
    GOOD("良品"),

    /**
     * 待检库存。
     */
    PENDING_INSPECTION("待检"),

    /**
     * 冻结库存。
     */
    FROZEN("冻结");

    /**
     * 中文展示名称。
     */
    private final String value;

    /**
     * 创建库存类型。
     *
     * @param value 中文展示名称
     */
    InventoryType(String value) {
        this.value = value;
    }

    /**
     * 获取数据库及接口使用的稳定编码。
     *
     * @return 库存类型编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取中文展示名称。
     *
     * @return 中文展示名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取存储值类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return String.class.getSimpleName();
    }
}
