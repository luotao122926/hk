package com.hk.system.calculation.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.calculation.domain.CalculationRuleInput;
import com.hk.system.calculation.domain.vo.CalculationRuleInputVO;
import com.hk.system.calculation.mapper.CalculationRuleInputMapper;
import com.hk.system.calculation.service.ICalculationRuleInputService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 计算规则输入参数服务实现。
 *
 * @author hk
 * @date 2026-08-19 15:20:00
 */
@Service
public class CalculationRuleInputServiceImpl
        extends BaseServiceImpl<CalculationRuleInputMapper, CalculationRuleInput, CalculationRuleInputVO>
        implements ICalculationRuleInputService {


    @Resource
    private CalculationRuleInputMapper calculationRuleInputMapper;

    /**
     * 根据规则标识集合批量查询输入参数。
     *
     * @param ruleIds 规则标识集合
     * @return 输入参数集合
     */
    @Override
    public List<CalculationRuleInput> selectByRuleIds(Collection<Long> ruleIds) {
        return ruleIds == null || ruleIds.isEmpty()
                ? List.of() : calculationRuleInputMapper.selectByRuleIds(ruleIds);
    }

    /**
     * 批量新增输入参数。
     *
     * @param inputs 输入参数集合
     * @return 新增数据量
     */
    @Override
    public int insertBatch(Collection<CalculationRuleInput> inputs) {
        return calculationRuleInputMapper.batchInsert(inputs);
    }

    /**
     * 根据规则标识集合批量删除输入参数。
     *
     * @param ruleIds 规则标识集合
     * @return 删除数据量
     */
    @Override
    public int deleteByRuleIds(Collection<Long> ruleIds) {
        return ruleIds == null || ruleIds.isEmpty() ? 0 : calculationRuleInputMapper.deleteByRuleIds(ruleIds);
    }


}
