package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.calculation.cache.CalculationRuleRedisCache;
import com.hk.common.calculation.model.CalculationInputDefinition;
import com.hk.common.calculation.model.CalculationResult;
import com.hk.common.calculation.model.CalculationRuleDefinition;
import com.hk.common.calculation.service.CalculationExpressionExecutor;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.convert.CalculationRuleConvert;
import com.hk.system.convert.CalculationRuleInputConvert;
import com.hk.system.domain.CalculationRule;
import com.hk.system.domain.CalculationRuleInput;
import com.hk.system.domain.dto.CalculationRuleDTO;
import com.hk.system.domain.dto.CalculationRuleInputDTO;
import com.hk.system.domain.dto.CalculationRuleTestDTO;
import com.hk.system.domain.vo.CalculationResultVO;
import com.hk.system.domain.vo.CalculationRuleVO;
import com.hk.system.mapper.CalculationRuleMapper;
import com.hk.system.service.ICalculationRuleInputService;
import com.hk.system.service.ICalculationRuleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 计算规则服务实现。
 *
 * @author hk
 * @date 2026-08-19 15:20:00
 */
@Service
@Slf4j
public class CalculationRuleServiceImpl extends ServiceImpl<CalculationRuleMapper, CalculationRule>
        implements ICalculationRuleService, ApplicationRunner {

    /**
     * 计算规则数据访问接口。
     */
    @Resource
    private CalculationRuleMapper calculationRuleMapper;

    /**
     * 计算规则输入参数服务。
     */
    @Resource
    private ICalculationRuleInputService calculationRuleInputService;

    /**
     * 计算规则模型转换器。
     */
    @Resource
    private CalculationRuleConvert calculationRuleConvert;

    /**
     * 计算规则输入参数模型转换器。
     */
    @Resource
    private CalculationRuleInputConvert calculationRuleInputConvert;

    /**
     * 计算表达式执行适配器。
     */
    @Resource
    private CalculationExpressionExecutor expressionExecutor;

    /**
     * 计算规则 Redis 缓存。
     */
    @Resource
    private CalculationRuleRedisCache ruleCache;

    /**
     * 根据条件查询计算规则列表。
     *
     * @param rule 查询条件
     * @return 计算规则列表
     */
    @Override
    public List<CalculationRule> selectCalculationRuleList(CalculationRule rule) {
        return calculationRuleMapper.selectCalculationRuleList(rule);
    }

    /**
     * 批量组装计算规则及其输入参数响应对象。
     *
     * @param rules 计算规则实体集合
     * @return 计算规则响应集合
     */
    @Override
    public List<CalculationRuleVO> assembleCalculationRuleVos(List<CalculationRule> rules) {
        return assembleRuleVos(rules);
    }

    /**
     * 根据规则标识查询计算规则及其输入参数。
     *
     * @param ruleId 规则标识
     * @return 计算规则详情，不存在时返回空
     */
    @Override
    public CalculationRuleVO selectCalculationRuleById(Long ruleId) {
        CalculationRule rule = getById(ruleId);
        return rule == null ? null : assembleRuleVo(rule, calculationRuleInputService.selectByRuleIds(List.of(ruleId)));
    }

    /**
     * 校验规则编码是否唯一。
     *
     * @param rule 计算规则
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkRuleCodeUnique(CalculationRule rule) {
        long currentId = StringUtils.isNull(rule.getRuleId()) ? -1L : rule.getRuleId();
        CalculationRule existing = calculationRuleMapper.selectByRuleCode(rule.getRuleCode());
        return StringUtils.isNull(existing) || existing.getRuleId() == currentId;
    }

    /**
     * 校验计算规则定义。
     *
     * @param rule 计算规则
     */
    @Override
    public void validateRule(CalculationRuleDTO rule) {
        expressionExecutor.validate(toDefinition(rule));
    }

    /**
     * 新增计算规则及其输入参数。
     *
     * @param request 计算规则请求
     * @param username 操作人
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveCalculationRule(CalculationRuleDTO request, String username) {
        CalculationRule rule = calculationRuleConvert.toEntity(request);
        normalizeDecimalScale(rule);
        rule.setCreateBy(username);
        if (!super.save(rule)) {
            return false;
        }
        List<CalculationRuleInput> inputs = buildInputs(rule.getRuleId(), request.getInputDefinitions(), username);
        calculationRuleInputService.insertBatch(inputs);
        afterCommit(() -> synchronizeRuleCache(rule, inputs));
        return true;
    }

    /**
     * 修改计算规则并全量替换输入参数。
     *
     * @param request 计算规则请求
     * @param username 操作人
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCalculationRule(CalculationRuleDTO request, String username) {
        CalculationRule original = getById(request.getRuleId());
        CalculationRule rule = calculationRuleConvert.toEntity(request);
        normalizeDecimalScale(rule);
        rule.setUpdateBy(username);
        if (!super.updateById(rule)) {
            return false;
        }
        calculationRuleInputService.deleteByRuleIds(List.of(rule.getRuleId()));
        List<CalculationRuleInput> inputs = buildInputs(rule.getRuleId(), request.getInputDefinitions(), username);
        calculationRuleInputService.insertBatch(inputs);
        CalculationRule current = getById(rule.getRuleId());
        afterCommit(() -> {
            if (original != null && !Objects.equals(original.getRuleCode(), current.getRuleCode())) {
                ruleCache.evict(original.getRuleCode());
            }
            synchronizeRuleCache(current, inputs);
        });
        return true;
    }

    /**
     * 使用未保存的规则执行在线测试。
     *
     * @param request 测试请求
     * @return 计算结果
     */
    @Override
    public CalculationResultVO testRule(CalculationRuleTestDTO request) {
        CalculationRuleDefinition definition = new CalculationRuleDefinition();
        definition.setExpression(request.getExpression());
        definition.setInputDefinitions(toInputDefinitions(request.getInputDefinitions()));
        definition.setResultType(request.getResultType());
        definition.setDecimalScale(request.getDecimalScale());
        definition.setStatus("0");
        return toResultVo(expressionExecutor.execute(definition, request.getInput()));
    }

    /**
     * 根据启用的规则编码从 Redis 执行计算。
     *
     * @param ruleCode 规则编码
     * @param input 输入数据
     * @return 计算结果
     */
    @Override
    public CalculationResultVO executeRule(String ruleCode, Map<String, Object> input) {
        return toResultVo(expressionExecutor.execute(ruleCode, input));
    }

    /**
     * 批量删除计算规则及其输入参数并清理缓存。
     *
     * @param ruleIds 规则标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteCalculationRuleByIds(Long[] ruleIds) {
        List<Long> ids = Arrays.asList(ruleIds);
        List<CalculationRule> rules = listByIds(ids);
        calculationRuleInputService.deleteByRuleIds(ids);
        if (!removeBatchByIds(ids)) {
            return 0;
        }
        afterCommit(() -> rules.forEach(rule -> ruleCache.evict(rule.getRuleCode())));
        return ruleIds.length;
    }

    /**
     * 清空并重新加载全部启用计算规则。
     */
    @Override
    public void reloadEnabledRules() {
        CalculationRule query = new CalculationRule();
        query.setStatus("0");
        List<CalculationRule> rules = calculationRuleMapper.selectCalculationRuleList(query);
        Map<Long, List<CalculationRuleInput>> inputGroups = groupInputs(rules);
        List<CalculationRuleDefinition> definitions = new ArrayList<>();
        for (CalculationRule rule : rules) {
            CalculationRuleDefinition definition = toDefinition(rule,
                    inputGroups.getOrDefault(rule.getRuleId(), List.of()));
            expressionExecutor.validate(definition);
            definitions.add(definition);
        }
        ruleCache.clear();
        ruleCache.putAll(definitions);
    }

    /**
     * 批量组装计算规则响应对象。
     *
     * @param rules 计算规则实体集合
     * @return 计算规则响应集合
     */
    private List<CalculationRuleVO> assembleRuleVos(List<CalculationRule> rules) {
        Map<Long, List<CalculationRuleInput>> inputGroups = groupInputs(rules);
        return rules.stream().map(rule -> assembleRuleVo(rule,
                inputGroups.getOrDefault(rule.getRuleId(), List.of()))).toList();
    }

    /**
     * 组装单个计算规则响应对象。
     *
     * @param rule 计算规则实体
     * @param inputs 输入参数实体集合
     * @return 计算规则响应对象
     */
    private CalculationRuleVO assembleRuleVo(CalculationRule rule, List<CalculationRuleInput> inputs) {
        CalculationRuleVO ruleVo = calculationRuleConvert.toVo(rule);
        ruleVo.setInputDefinitions(calculationRuleInputConvert.toVoList(inputs));
        return ruleVo;
    }

    /**
     * 批量查询并按规则标识分组输入参数。
     *
     * @param rules 计算规则实体集合
     * @return 规则标识与输入参数集合映射
     */
    private Map<Long, List<CalculationRuleInput>> groupInputs(List<CalculationRule> rules) {
        List<Long> ruleIds = rules.stream().map(CalculationRule::getRuleId).filter(Objects::nonNull).toList();
        if (ruleIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return calculationRuleInputService.selectByRuleIds(ruleIds).stream()
                .collect(Collectors.groupingBy(CalculationRuleInput::getRuleId, LinkedHashMap::new,
                        Collectors.toList()));
    }

    /**
     * 构建待批量保存的输入参数实体。
     *
     * @param ruleId 规则标识
     * @param definitions 输入参数请求集合
     * @param username 操作人
     * @return 输入参数实体集合
     */
    private List<CalculationRuleInput> buildInputs(Long ruleId, List<CalculationRuleInputDTO> definitions,
                                                   String username) {
        List<CalculationRuleInputDTO> source = definitions == null ? List.of() : definitions;
        List<CalculationRuleInput> inputs = new ArrayList<>(source.size());
        for (int index = 0; index < source.size(); index++) {
            CalculationRuleInput input = calculationRuleInputConvert.toEntity(source.get(index));
            input.setInputId(null);
            input.setRuleId(ruleId);
            normalizeInputDecimalScale(input);
            input.setOrderNum(index + 1);
            input.setStatus(StringUtils.isEmpty(input.getStatus()) ? "0" : input.getStatus());
            input.setCreateBy(username);
            inputs.add(input);
        }
        return inputs;
    }

    /**
     * 根据规则状态写入或删除缓存。
     *
     * @param rule 计算规则
     * @param inputs 输入参数集合
     */
    private void synchronizeRuleCache(CalculationRule rule, List<CalculationRuleInput> inputs) {
        if (rule != null && "0".equals(rule.getStatus())) {
            ruleCache.put(toDefinition(rule, inputs));
        } else if (rule != null) {
            ruleCache.evict(rule.getRuleCode());
        }
    }

    /**
     * 将计算规则请求转换为公共缓存定义。
     *
     * @param rule 计算规则请求
     * @return 公共缓存定义
     */
    private CalculationRuleDefinition toDefinition(CalculationRuleDTO rule) {
        CalculationRuleDefinition definition = new CalculationRuleDefinition();
        definition.setRuleCode(rule.getRuleCode());
        definition.setRuleName(rule.getRuleName());
        definition.setExpression(rule.getExpression());
        definition.setInputDefinitions(toInputDefinitions(rule.getInputDefinitions()));
        definition.setResultType(rule.getResultType());
        definition.setDecimalScale(rule.getDecimalScale());
        definition.setStatus(rule.getStatus());
        return definition;
    }

    /**
     * 将数据库实体转换为公共缓存定义。
     *
     * @param rule 数据库计算规则
     * @param inputs 输入参数实体集合
     * @return 公共缓存定义
     */
    private CalculationRuleDefinition toDefinition(CalculationRule rule, List<CalculationRuleInput> inputs) {
        CalculationRuleDefinition definition = new CalculationRuleDefinition();
        definition.setRuleCode(rule.getRuleCode());
        definition.setRuleName(rule.getRuleName());
        definition.setExpression(rule.getExpression());
        definition.setInputDefinitions(inputs.stream().map(this::toInputDefinition).toList());
        definition.setResultType(rule.getResultType());
        definition.setDecimalScale(rule.getDecimalScale());
        definition.setStatus(rule.getStatus());
        return definition;
    }

    /**
     * 将输入参数请求集合转换为公共计算定义集合。
     *
     * @param inputs 输入参数请求集合
     * @return 公共计算定义集合
     */
    private List<CalculationInputDefinition> toInputDefinitions(Collection<CalculationRuleInputDTO> inputs) {
        return inputs == null ? List.of() : inputs.stream().map(this::toInputDefinition).toList();
    }

    /**
     * 将输入参数请求转换为公共计算定义。
     *
     * @param input 输入参数请求
     * @return 公共计算定义
     */
    private CalculationInputDefinition toInputDefinition(CalculationRuleInputDTO input) {
        return createInputDefinition(input.getInputName(), input.getInputLabel(), input.getInputType(),
                input.getDecimalScale(), input.getRequired(), input.getDefaultValue());
    }

    /**
     * 将输入参数实体转换为公共计算定义。
     *
     * @param input 输入参数实体
     * @return 公共计算定义
     */
    private CalculationInputDefinition toInputDefinition(CalculationRuleInput input) {
        return createInputDefinition(input.getInputName(), input.getInputLabel(), input.getInputType(),
                input.getDecimalScale(), input.getRequired(), input.getDefaultValue());
    }

    /**
     * 创建公共输入参数定义。
     *
     * @param name 变量名
     * @param label 显示名称
     * @param type 数据类型
     * @param decimalScale 数字输入值小数位数
     * @param required 是否必填
     * @param defaultValue 默认值
     * @return 公共输入参数定义
     */
    private CalculationInputDefinition createInputDefinition(String name, String label, String type,
                                                             Integer decimalScale, Boolean required,
                                                             Object defaultValue) {
        CalculationInputDefinition definition = new CalculationInputDefinition();
        definition.setName(name);
        definition.setLabel(label);
        definition.setType(type);
        definition.setDecimalScale(decimalScale);
        definition.setRequired(required);
        definition.setDefaultValue(defaultValue);
        return definition;
    }

    /**
     * 根据输入参数类型标准化数字输入值小数位数。
     *
     * @param input 输入参数实体
     */
    private void normalizeInputDecimalScale(CalculationRuleInput input) {
        if (!"NUMBER".equalsIgnoreCase(input.getInputType())) {
            input.setDecimalScale(null);
        } else if (input.getDecimalScale() == null) {
            input.setDecimalScale(2);
        }
    }

    /**
     * 将公共计算结果转换为系统响应对象。
     *
     * @param result 公共计算结果
     * @return 系统响应对象
     */
    private CalculationResultVO toResultVo(CalculationResult result) {
        CalculationResultVO resultVo = new CalculationResultVO();
        resultVo.setRuleCode(result.getRuleCode());
        resultVo.setResultType(result.getResultType());
        resultVo.setResult(result.getResult());
        resultVo.setElapsedMillis(result.getElapsedMillis());
        return resultVo;
    }

    /**
     * 根据结果类型标准化数字结果小数位数。
     *
     * @param rule 计算规则
     */
    private void normalizeDecimalScale(CalculationRule rule) {
        if (!"NUMBER".equalsIgnoreCase(rule.getResultType())) {
            rule.setDecimalScale(null);
        } else if (rule.getDecimalScale() == null) {
            rule.setDecimalScale(2);
        }
    }

    /**
     * 在数据库事务成功提交后执行缓存同步。
     *
     * @param action 缓存同步操作
     */
    private void afterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            /**
             * 数据库事务提交成功后同步缓存。
             */
            @Override
            public void afterCommit() {
                try {
                    action.run();
                } catch (Exception exception) {
                    log.error("数据库事务已提交，计算规则 Redis 缓存同步失败", exception);
                }
            }
        });
    }

    /**
     * 系统启动完成后重建全部启用规则缓存。
     *
     * @param args 启动参数
     */
    @Override
    public void run(@NonNull ApplicationArguments args) {
        try {
            reloadEnabledRules();
            log.info("计算规则 Redis 缓存加载完成");
        } catch (Exception exception) {
            log.error("计算规则 Redis 缓存加载失败，规则计算将不可用", exception);
        }
    }
}
