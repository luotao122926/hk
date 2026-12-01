package com.hk.basicdata.material.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 工艺类型枚举。
 *
 * @author hk
 * @date 2026-10-27 15:00:00
 */
public enum ProcessType implements BaseCodeEnum {

    /**
     * 硅溶胶。
     */
    SILICA_SOL("硅溶胶", "硅溶胶"),

    /**
     * 复合。
     */
    COMPOSITE("复合", "复合");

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
     * 创建工艺类型。
     *
     * @param code  存储编码
     * @param value 展示名称
     */
    ProcessType(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 根据业务编码解析工艺类型，拒绝未定义的类别。
     *
     * @param code 工艺类型编码
     * @return 对应工艺类型，空编码返回空
     * @throws IllegalArgumentException 编码不属于已定义的类别时抛出
     */
    @JsonCreator
    public static ProcessType fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        for (ProcessType category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        throw new IllegalArgumentException("工艺类型取值不合法");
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
