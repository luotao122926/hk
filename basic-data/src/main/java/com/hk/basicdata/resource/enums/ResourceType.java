package com.hk.basicdata.resource.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 资源类型。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public enum ResourceType implements BaseCodeEnum {

    /**
     * 人。
     */
    PERSON("人"),

    /**
     * 设备。
     */
    EQUIPMENT("设备"),

    /**
     * 工装。
     */
    TOOL("工装"),

    /**
     * 产线。
     */
    PRODUCTION_LINE("产线");

    /**
     * 中文名称。
     */
    private String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    ResourceType(String value) {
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
