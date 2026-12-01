package com.hk.basicdata.material.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 材料枚举。
 *
 * @author hk
 * @date 2026-12-01 12:00:00
 */
public enum ItemMaterial implements BaseCodeEnum {

    /**
     * 镍合金。
     */
    NICKEL_ALLOY("镍合金", "镍合金"),

    /**
     * 不锈钢。
     */
    STAINLESS_STEEL("不锈钢", "不锈钢"),

    /**
     * 双相钢。
     */
    DUPLEX_STEEL("双相钢", "双相钢"),

    /**
     * 高温合金。
     */
    HIGH_TEMPERATURE_ALLOY("高温合金", "高温合金");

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
     * 创建材料。
     *
     * @param code  存储编码
     * @param value 展示名称
     */
    ItemMaterial(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 根据业务编码解析材料，拒绝未定义的类别。
     *
     * @param code 材料编码
     * @return 对应材料，空编码返回空
     * @throws IllegalArgumentException 编码不属于已定义的类别时抛出
     */
    @JsonCreator
    public static ItemMaterial fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        for (ItemMaterial category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        throw new IllegalArgumentException("材料取值不合法");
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
