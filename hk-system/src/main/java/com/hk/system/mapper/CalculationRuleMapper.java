package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.CalculationRule;

import java.util.List;

/**
 * 计算规则数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
public interface CalculationRuleMapper extends BaseMapper<CalculationRule> {

    /**
     * 根据条件查询计算规则列表。
     *
     * @param rule 查询条件
     * @return 计算规则列表
     */
    List<CalculationRule> selectCalculationRuleList(CalculationRule rule);

    /**
     * 根据规则编码查询计算规则。
     *
     * @param ruleCode 规则编码
     * @return 计算规则，不存在时返回空
     */
    CalculationRule selectByRuleCode(String ruleCode);
}
