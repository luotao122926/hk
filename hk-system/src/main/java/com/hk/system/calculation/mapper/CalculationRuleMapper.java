package com.hk.system.calculation.mapper;

import com.hk.system.calculation.domain.dto.CalculationRuleDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.calculation.domain.CalculationRule;
import com.hk.system.calculation.domain.vo.CalculationRuleVO;

import java.util.List;

/**
 * 计算规则数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
public interface CalculationRuleMapper extends BatchMapper<CalculationRule> {

    /**
     * 根据条件查询计算规则列表。
     *
     * @param rule 查询条件
     * @return 计算规则列表
     */
    List<CalculationRuleVO> selectCalculationRuleList(CalculationRuleDTO rule);

    /**
     * 根据规则编码查询计算规则。
     *
     * @param ruleCode 规则编码
     * @return 计算规则，不存在时返回空
     */
    CalculationRuleVO selectByRuleCode(String ruleCode);
}
