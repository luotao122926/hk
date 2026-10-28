package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 计算规则输入参数实体。
 *
 * @author hk
 * @date 2026-08-19 15:20:00
 */
@Getter
@Setter
@TableName("sys_calculation_rule_input")
public class CalculationRuleInput extends BaseEntity {

    /**
     * 输入参数标识。
     */
    @TableId(value = "input_id", type = IdType.AUTO)
    private Long inputId;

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
    @TableField("required_flag")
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
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

}
