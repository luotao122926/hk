package com.hk.system.calculation.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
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
     * 获取业务状态，并按当前业务规则校验。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
