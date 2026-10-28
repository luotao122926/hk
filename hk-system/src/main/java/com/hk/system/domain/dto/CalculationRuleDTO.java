package com.hk.system.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 计算规则请求对象。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@Getter
@Setter
public class CalculationRuleDTO extends BaseDTO {

    /**
     * 计算规则标识。
     */
    private Long ruleId;

    /**
     * 计算规则编码。
     */
    @NotBlank(message = "规则编码不能为空")
    @Size(max = 100, message = "规则编码不能超过100个字符")
    private String ruleCode;

    /**
     * 计算规则名称。
     */
    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称不能超过100个字符")
    private String ruleName;

    /**
     * 计算表达式。
     */
    @NotBlank(message = "计算表达式不能为空")
    @Size(max = 2000, message = "计算表达式不能超过2000个字符")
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
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
