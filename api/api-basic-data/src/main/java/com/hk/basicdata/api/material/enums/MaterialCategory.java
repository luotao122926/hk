package com.hk.basicdata.api.material.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 物料类别枚举。
 *
 * @author hk
 * @date 2026-10-27 15:00:00
 */
public enum MaterialCategory implements BaseCodeEnum {

    /**
     * 成品。
     */
    FINISHED("成品", "成品"),

    /**
     * 半成品。
     */
    SEMI_FINISHED("半成品", "半成品"),

    /**
     * 原材料。
     */
    RAW_MATERIAL("原材料", "原材料");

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
     * 创建物料类别。
     *
     * @param code  存储编码
     * @param value 展示名称
     */
    MaterialCategory(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 根据业务编码解析物料类别，拒绝未定义的类别。
     *
     * @param code 物料类别编码
     * @return 对应物料类别，空编码返回空
     * @throws IllegalArgumentException 编码不属于已定义的类别时抛出
     */
    @JsonCreator
    public static MaterialCategory fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        for (MaterialCategory category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        throw new IllegalArgumentException("物料类别必须为成品、半成品或原材料");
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
