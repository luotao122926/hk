package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.CalculationRuleInput;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 计算规则输入参数数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 15:20:00
 */
public interface CalculationRuleInputMapper extends BaseMapper<CalculationRuleInput> {

    /**
     * 根据规则标识集合批量查询输入参数。
     *
     * @param ruleIds 规则标识集合
     * @return 输入参数集合
     */
    List<CalculationRuleInput> selectByRuleIds(@Param("ruleIds") Collection<Long> ruleIds);

    /**
     * 批量新增输入参数。
     *
     * @param inputs 输入参数集合
     * @return 新增数据量
     */
    int insertBatch(@Param("inputs") Collection<CalculationRuleInput> inputs);

    /**
     * 根据规则标识集合批量删除输入参数。
     *
     * @param ruleIds 规则标识集合
     * @return 删除数据量
     */
    int deleteByRuleIds(@Param("ruleIds") Collection<Long> ruleIds);
}
