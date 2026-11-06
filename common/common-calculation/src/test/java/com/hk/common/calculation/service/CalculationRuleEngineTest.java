package com.hk.common.calculation.service;

import com.hk.common.calculation.model.CalculationInputDefinition;
import com.hk.common.calculation.model.CalculationResult;
import com.hk.common.calculation.model.CalculationRuleDefinition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 公共计算规则引擎测试。
 *
 * @author hk
 * @date 2026-08-19 18:30:00
 */
class CalculationRuleEngineTest {

    /**
     * 验证除法计算能够按规则配置保留小数位数。
     */
    @Test
    void shouldApplyConfiguredDecimalScaleToDivisionResult() {
        CalculationRuleEngine engine = new CalculationRuleEngine(null);
        CalculationRuleDefinition definition = new CalculationRuleDefinition();
        definition.setExpression("pb / 1024");
        CalculationInputDefinition inputDefinition = new CalculationInputDefinition();
        inputDefinition.setName("pb");
        inputDefinition.setLabel("PB");
        inputDefinition.setType("NUMBER");
        inputDefinition.setDecimalScale(2);
        inputDefinition.setRequired(Boolean.TRUE);
        definition.setInputDefinitions(List.of(inputDefinition));
        definition.setResultType("NUMBER");
        definition.setDecimalScale(4);

        CalculationResult result = engine.execute(definition, Map.of("pb", 1));

        assertEquals(new BigDecimal("0.0010"), result.getResult());
    }

    /**
     * 验证数字输入值按照参数配置保留小数位数后参与计算。
     */
    @Test
    void shouldApplyInputDecimalScaleBeforeCalculation() {
        CalculationRuleEngine engine = new CalculationRuleEngine(null);
        CalculationRuleDefinition definition = new CalculationRuleDefinition();
        definition.setExpression("amount");
        CalculationInputDefinition inputDefinition = new CalculationInputDefinition();
        inputDefinition.setName("amount");
        inputDefinition.setLabel("金额");
        inputDefinition.setType("NUMBER");
        inputDefinition.setDecimalScale(2);
        inputDefinition.setRequired(Boolean.TRUE);
        definition.setInputDefinitions(List.of(inputDefinition));
        definition.setResultType("NUMBER");
        definition.setDecimalScale(4);

        CalculationResult result = engine.execute(definition, Map.of("amount", "1.235"));

        assertEquals(new BigDecimal("1.2400"), result.getResult());
    }

    /**
     * 验证历史类型编码的大小写规范化、输入转换和字符串结果保持兼容。
     *
     * @param inputType  输入类型编码
     * @param inputValue 原始输入值
     * @param expected   期望输出值
     */
    @ParameterizedTest
    @CsvSource({
            "string, example, example",
            "boolean, true, true",
            "date, 2026-10-15, 2026-10-15",
            "datetime, 2026-10-15 12:30:00, 2026-10-15T12:30"
    })
    void shouldKeepInputConversionsCompatible(String inputType, String inputValue, String expected) {
        CalculationInputDefinition input = new CalculationInputDefinition();
        input.setName("value");
        input.setType(" " + inputType + " ");
        CalculationRuleDefinition definition = new CalculationRuleDefinition();
        definition.setExpression("value");
        definition.setInputDefinitions(List.of(input));
        definition.setResultType(" string ");

        CalculationResult result = new CalculationRuleEngine(null).execute(definition, Map.of("value", inputValue));

        assertEquals(expected, result.getResult());
        assertEquals("STRING", result.getResultType());
    }
}
