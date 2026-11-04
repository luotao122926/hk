package com.hk.system.calculation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.calculation.domain.CalculationRule;
import com.hk.system.calculation.domain.dto.CalculationRuleDTO;
import com.hk.system.calculation.domain.dto.CalculationRuleTestDTO;
import com.hk.system.calculation.domain.vo.CalculationResultVO;
import com.hk.system.calculation.domain.vo.CalculationRuleVO;

import java.util.List;
import java.util.Map;

/**
 * 计算规则服务。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
public interface ICalculationRuleService extends IService<CalculationRule> {

    /**
     * 根据条件查询计算规则列表。
     *
     * @param rule 查询条件
     * @return 计算规则列表
     */
    List<CalculationRule> selectCalculationRuleList(CalculationRuleDTO rule);

    /**
     * 批量组装计算规则及其输入参数响应对象。
     *
     * @param rules 计算规则实体集合
     * @return 计算规则响应集合
     */
    List<CalculationRuleVO> assembleCalculationRuleVos(List<CalculationRule> rules);

    /**
     * 根据规则标识查询计算规则及其输入参数。
     *
     * @param ruleId 规则标识
     * @return 计算规则详情，不存在时返回空
     */
    CalculationRuleVO selectCalculationRuleById(Long ruleId);

    /**
     * 仅根据规则编码校验唯一性，不排除当前记录。
     *
     * @param ruleCode 规则编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkRuleCodeUnique(String ruleCode);

    /**
     * 校验计算规则定义。
     *
     * @param rule 计算规则
     */
    void validateRule(CalculationRuleDTO rule);

    /**
     * 新增计算规则及其输入参数。
     *
     * @param rule     计算规则请求
     * @param username 操作人
     * @return 是否新增成功
     */
    boolean saveCalculationRule(CalculationRuleDTO rule, String username);

    /**
     * 修改计算规则并全量替换输入参数。
     *
     * @param rule     计算规则请求
     * @param username 操作人
     * @return 是否修改成功
     */
    boolean updateCalculationRule(CalculationRuleDTO rule, String username);

    /**
     * 使用未保存的规则执行在线测试。
     *
     * @param request 测试请求
     * @return 计算结果
     */
    CalculationResultVO testRule(CalculationRuleTestDTO request);

    /**
     * 根据启用的规则编码执行计算。
     *
     * @param ruleCode 规则编码
     * @param input    输入数据
     * @return 计算结果
     */
    CalculationResultVO executeRule(String ruleCode, Map<String, Object> input);

    /**
     * 批量删除计算规则。
     *
     * @param ruleIds 规则标识数组
     * @return 删除的数据量
     */
    int deleteCalculationRuleByIds(Long[] ruleIds);

    /**
     * 清空并重新加载全部启用计算规则。
     */
    void reloadEnabledRules();
}
