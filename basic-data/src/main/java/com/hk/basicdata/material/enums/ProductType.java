package com.hk.basicdata.material.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 产品类型枚举。
 *
 * @author hk
 * @date 2026-10-27 15:00:00
 */
public enum ProductType implements BaseCodeEnum {

    /**
     * 叶片。
     */
    BLADE("叶片", "叶片"),

    /**
     * 锭料。
     */
    INGOT("锭料", "锭料"),

    /**
     * 泵壳。
     */
    PUMP_CASING("泵壳", "泵壳"),

    /**
     * 阀体。
     */
    VALVE_BODY("阀体", "阀体"),

    /**
     * 机匣。
     */
    CASING("机匣", "机匣");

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
     * 创建产品类型。
     *
     * @param code  存储编码
     * @param value 展示名称
     */
    ProductType(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 根据业务编码解析产品类型，拒绝未定义的类别。
     *
     * @param code 产品类型编码
     * @return 对应产品类型，空编码返回空
     * @throws IllegalArgumentException 编码不属于已定义的类别时抛出
     */
    @JsonCreator
    public static ProductType fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        for (ProductType category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        throw new IllegalArgumentException("产品类型取值不合法");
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
