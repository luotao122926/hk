package com.hk.system.calculation.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 计算规则输入参数响应对象。
 *
 * @author hk
 * @date 2026-08-19 15:20:00
 */
@Getter
@Setter
public class CalculationRuleInputVO extends BaseVO {

    /**
     * 输入参数标识。
     */
    private Long id;

    /**
     * 所属计算规则标识。
     */
    private Long ruleId;

    /**
     * 计算规则编码快照。
     */
    private String ruleCode;

    /**
     * 计算规则名称快照。
     */
    private String ruleName;

    /**
     * 所属计算规则。
     */
    private CalculationRuleVO rule;

    /**
     * 表达式变量名。
     */
    private String inputName;

    /**
     * 参数显示名称。
     */
    private String inputLabel;

    /**
     * 参数数据类型。
     */
    private String inputType;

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
    private String defaultValue;

    /**
     * 参数显示顺序。
     */
    private Integer orderNum;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;

}
