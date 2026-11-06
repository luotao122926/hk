package com.hk.system.calculation.domain.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 计算规则校验结果。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@Getter
@Setter
public class CalculationRuleValidationVO {

    /**
     * 公式是否校验通过。
     */
    private Boolean valid;

    /**
     * 校验结果说明。
     */
    private String message;
}
