package com.hk.basicdata.api.material.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 物料获取方式枚举。
 *
 * @author hk
 * @date 2026-10-26 17:00:00
 */
public enum ItemMakeOrBuy implements BaseCodeEnum {

    /**
     * 采购。
     */
    BUY("采购", "采购"),

    /**
     * 自制。
     */
    MAKE("自制", "自制");

    /**
     * 存储编码。
     */
    @EnumValue
    private final String code;

    /**
     * 展示名称。
     */
    private final String value;

    /**
     * 创建物料获取方式。
     *
     * @param code  存储编码
     * @param value 展示名称
     */
    ItemMakeOrBuy(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 根据业务编码解析获取方式，拒绝未定义的值。
     *
     * @param code 获取方式编码
     * @return 对应获取方式，空编码返回空
     * @throws IllegalArgumentException 编码不属于采购或自制时抛出
     */
    @JsonCreator
    public static ItemMakeOrBuy fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        for (ItemMakeOrBuy mode : values()) {
            if (mode.getCode().equals(code)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("获取方式必须为采购或自制");
    }

    /**
     * 获取存储编码。
     *
     * @return 存储编码
     */
    @Override
    @JsonValue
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
        return "String";
    }
}
