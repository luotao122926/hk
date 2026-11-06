package com.hk.system.calculation.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 计算规则测试请求对象。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@Getter
@Setter
public class CalculationRuleTestDTO {

    /**
     * 待测试的计算表达式。
     */
    @NotBlank(message = "计算表达式不能为空")
    private String expression;

    /**
     * 输入参数定义集合。
     */
    @Valid
    private List<CalculationRuleInputDTO> inputDefinitions = new ArrayList<>();

    /**
     * 计算结果类型。
     */
    @NotBlank(message = "返回类型不能为空")
    private String resultType;

    /**
     * 数字结果保留的小数位数，非数字结果为空。
     */
    @Min(value = 0, message = "小数位数不能小于0")
    @Max(value = 10, message = "小数位数不能大于10")
    private Integer decimalScale;

    /**
     * 测试输入数据。
     */
    @NotNull(message = "测试输入数据不能为空")
    private Map<String, Object> input;
}
