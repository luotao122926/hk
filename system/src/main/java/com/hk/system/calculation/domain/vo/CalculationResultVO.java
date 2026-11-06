package com.hk.system.calculation.domain.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 计算规则执行结果。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@Getter
@Setter
public class CalculationResultVO {

    /**
     * 规则编码，临时测试时为空。
     */
    private String ruleCode;

    /**
     * 计算结果类型。
     */
    private String resultType;

    /**
     * 计算结果。
     */
    private Object result;

    /**
     * 执行耗时毫秒数。
     */
    private Long elapsedMillis;
}
