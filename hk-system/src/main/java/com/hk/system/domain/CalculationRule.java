package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 计算规则实体。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@Getter
@Setter
@TableName("sys_calculation_rule")
public class CalculationRule extends BaseEntity {

    /**
     * 计算规则标识。
     */
    @TableId(value = "rule_id", type = IdType.AUTO)
    private Long ruleId;

    /**
     * 计算规则编码。
     */
    private String ruleCode;

    /**
     * 计算规则名称。
     */
    private String ruleName;

    /**
     * 计算表达式。
     */
    private String expression;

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
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
