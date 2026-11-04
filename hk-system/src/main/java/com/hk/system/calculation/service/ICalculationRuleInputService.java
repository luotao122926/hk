package com.hk.system.calculation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.calculation.domain.CalculationRuleInput;

import java.util.Collection;
import java.util.List;

/**
 * 计算规则输入参数服务。
 *
 * @author hk
 * @date 2026-08-19 15:20:00
 */
public interface ICalculationRuleInputService extends IService<CalculationRuleInput> {

    /**
     * 根据规则标识集合批量查询输入参数。
     *
     * @param ruleIds 规则标识集合
     * @return 输入参数集合
     */
    List<CalculationRuleInput> selectByRuleIds(Collection<Long> ruleIds);

    /**
     * 批量新增输入参数。
     *
     * @param inputs 输入参数集合
     * @return 新增数据量
     */
    int insertBatch(Collection<CalculationRuleInput> inputs);

    /**
     * 根据规则标识集合批量删除输入参数。
     *
     * @param ruleIds 规则标识集合
     * @return 删除数据量
     */
    int deleteByRuleIds(Collection<Long> ruleIds);
}
