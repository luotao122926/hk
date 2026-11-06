package com.hk.basicdata.planning.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 计划单元建行规则。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public enum PlanUnitGrowthRule implements BaseCodeEnum {

    /**
     * 有需求处建行。
     */
    DEMAND("有需求处建行"),

    /**
     * 有供应方法处建行。
     */
    SUPPLY("有供应方法处建行"),

    /**
     * 有库存处建行。
     */
    INVENTORY("有库存处建行");

    /**
     * 中文名称。
     */
    private String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    PlanUnitGrowthRule(String value) {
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

