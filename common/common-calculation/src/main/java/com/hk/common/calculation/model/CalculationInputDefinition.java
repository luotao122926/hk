package com.hk.common.calculation.model;

import lombok.Getter;
import lombok.Setter;

/**
 * 计算规则输入参数定义。
 *
 * @author hk
 * @date 2026-08-19 17:00:00
 */
@Getter
@Setter
public class CalculationInputDefinition {

    /**
     * 表达式变量名。
     */
    private String name;

    /**
     * 参数显示名称。
     */
    private String label;

    /**
     * 参数数据类型。
     */
    private String type;

    /**
     * 数字输入值保留的小数位数，非数字输入为空。
     */
    private Integer decimalScale;

    /**
     * 是否必填。
     */
    private Boolean required;

    /**
     * 参数默认值。
     */
    private Object defaultValue;
}
