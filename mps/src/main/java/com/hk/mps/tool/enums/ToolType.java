package com.hk.mps.tool.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 模具工装类型。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
public enum ToolType implements BaseCodeEnum {

    /**
     * 模具。
     */
    MOLD("模具"),

    /**
     * 工装。
     */
    FIXTURE("工装");

    /**
     * 类型中文展示值。
     */
    private final String value;

    /**
     * 创建类型。
     *
     * @param value 中文展示值
     */
    ToolType(String value) {
        this.value = value;
    }

    /**
     * 获取稳定类型编码。
     *
     * @return 枚举名称
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取类型展示值。
     *
     * @return 中文类型名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
