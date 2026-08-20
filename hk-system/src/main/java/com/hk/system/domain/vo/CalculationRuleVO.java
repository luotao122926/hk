package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 计算规则响应对象。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@Getter
@Setter
public class CalculationRuleVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 计算规则标识。
     */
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
     * 输入参数定义集合。
     */
    private List<CalculationRuleInputVO> inputDefinitions = new ArrayList<>();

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
    private String status;
}
