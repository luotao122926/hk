package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 计算规则输入参数请求对象。
 *
 * @author hk
 * @date 2026-08-19 15:20:00
 */
@Getter
@Setter
public class CalculationRuleInputDTO extends BaseDTO {

    /**
     * 输入参数标识。
     */
    private Long inputId;

    /**
     * 所属计算规则标识。
     */
    private Long ruleId;

    /**
     * 表达式变量名。
     */
    @NotBlank(message = "变量名不能为空")
    @Pattern(regexp = "[A-Za-z_][A-Za-z0-9_]*", message = "变量名只能包含字母、数字和下划线，且不能以数字开头")
    @Size(max = 100, message = "变量名不能超过100个字符")
    private String inputName;

    /**
     * 参数显示名称。
     */
    @NotBlank(message = "参数显示名称不能为空")
    @Size(max = 100, message = "参数显示名称不能超过100个字符")
    private String inputLabel;

    /**
     * 参数数据类型。
     */
    @NotBlank(message = "参数数据类型不能为空")
    private String inputType;

    /**
     * 数字输入值保留的小数位数，非数字输入为空。
     */
    @Min(value = 0, message = "输入参数小数位数不能小于0")
    @Max(value = 10, message = "输入参数小数位数不能大于10")
    private Integer decimalScale;

    /**
     * 是否必填。
     */
    private Boolean required;

    /**
     * 参数默认值。
     */
    @Size(max = 500, message = "参数默认值不能超过500个字符")
    private String defaultValue;

    /**
     * 参数显示顺序。
     */
    private Integer orderNum;
}
