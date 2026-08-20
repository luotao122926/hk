package com.hk.common.calculation.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 跨服务共享的计算规则缓存定义。
 *
 * @author hk
 * @date 2026-08-19 17:00:00
 */
@Getter
@Setter
public class CalculationRuleDefinition implements Serializable {

    /**
     * 序列化版本号。
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则编码。
     */
    private String ruleCode;

    /**
     * 规则名称。
     */
    private String ruleName;

    /**
     * 计算表达式。
     */
    private String expression;

    /**
     * 输入参数定义集合。
     */
    private List<CalculationInputDefinition> inputDefinitions;

    /**
     * 计算结果类型。
     */
    private String resultType;

    /**
     * 数字结果保留的小数位数，非数字结果为空。
     */
    private Integer decimalScale;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
