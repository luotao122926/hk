package com.hk.system.calculation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.calculation.domain.CalculationRuleInput;
import com.hk.system.calculation.domain.vo.CalculationRuleInputVO;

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
    List<CalculationRuleInputVO> selectByRuleIds(Collection<Long> ruleIds);

    /**
     * 根据规则标识集合批量删除输入参数。
     *
     * @param ruleIds 规则标识集合
     * @return 删除数据量
     */
    int deleteByRuleIds(Collection<Long> ruleIds);
}
