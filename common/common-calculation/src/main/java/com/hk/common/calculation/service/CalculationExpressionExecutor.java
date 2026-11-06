package com.hk.common.calculation.service;

import com.hk.common.calculation.model.CalculationResult;
import com.hk.common.calculation.model.CalculationRuleDefinition;

import java.util.Map;

/**
 * 公共计算表达式执行器。
 *
 * @author hk
 * @date 2026-08-19 18:00:00
 */
public class CalculationExpressionExecutor {

    /**
     * 公共计算规则引擎。
     */
    private final CalculationRuleEngine calculationRuleEngine;

    /**
     * 创建公共计算表达式执行器。
     *
     * @param calculationRuleEngine 公共计算规则引擎
     */
    public CalculationExpressionExecutor(CalculationRuleEngine calculationRuleEngine) {
        this.calculationRuleEngine = calculationRuleEngine;
    }

    /**
     * 校验计算规则定义。
     *
     * @param definition 计算规则定义
     */
    public void validate(CalculationRuleDefinition definition) {
        calculationRuleEngine.validate(definition);
    }

    /**
     * 直接执行指定的计算规则定义，适用于规则保存前测试。
     *
     * @param definition 计算规则定义
     * @param input      输入参数
     * @return 公共计算结果
     */
    public CalculationResult execute(CalculationRuleDefinition definition, Map<String, Object> input) {
        return calculationRuleEngine.execute(definition, input);
    }

    /**
     * 根据规则编码从 Redis 获取规则并执行计算。
     *
     * @param ruleCode 规则编码
     * @param input    输入参数
     * @return 公共计算结果
     */
    public CalculationResult execute(String ruleCode, Map<String, Object> input) {
        return calculationRuleEngine.execute(ruleCode, input);
    }
}
