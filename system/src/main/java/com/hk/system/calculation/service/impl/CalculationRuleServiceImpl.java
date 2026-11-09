package com.hk.system.calculation.service.impl;

import com.hk.common.calculation.cache.CalculationRuleRedisCache;
import com.hk.common.calculation.model.CalculationInputDefinition;
import com.hk.common.calculation.model.CalculationResult;
import com.hk.common.calculation.model.CalculationRuleDefinition;
import com.hk.common.calculation.service.CalculationExpressionExecutor;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.DataType;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.bean.BeanValidators;
import com.hk.system.calculation.convert.CalculationRuleConvert;
import com.hk.system.calculation.convert.CalculationRuleInputConvert;
import com.hk.system.calculation.domain.CalculationRule;
import com.hk.system.calculation.domain.CalculationRuleInput;
import com.hk.system.calculation.domain.dto.CalculationRuleDTO;
import com.hk.system.calculation.domain.dto.CalculationRuleInputDTO;
import com.hk.system.calculation.domain.dto.CalculationRuleTestDTO;
import com.hk.system.calculation.domain.vo.CalculationResultVO;
import com.hk.system.calculation.domain.vo.CalculationRuleVO;
import com.hk.system.calculation.domain.vo.CalculationRuleInputVO;
import com.hk.system.calculation.mapper.CalculationRuleMapper;
import com.hk.system.calculation.service.ICalculationRuleInputService;
import com.hk.system.calculation.service.ICalculationRuleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 计算规则服务实现。
 *
 * @author hk
 * @date 2026-11-04 15:00:00
 */
@Service
@Slf4j
public class CalculationRuleServiceImpl extends BaseServiceImpl<CalculationRuleMapper, CalculationRule, CalculationRuleVO>
        implements ICalculationRuleService, ApplicationRunner {

    @Resource
    private CalculationRuleMapper calculationRuleMapper;

    @Resource
    private ICalculationRuleInputService calculationRuleInputService;

    @Resource
    private CalculationRuleConvert calculationRuleConvert;

    @Resource
    private CalculationRuleInputConvert calculationRuleInputConvert;

    @Resource
    private CalculationExpressionExecutor expressionExecutor;

    @Resource
    private CalculationRuleRedisCache ruleCache;

    /**
     * 根据条件查询计算规则列表。
     *
     * @param rule 查询条件
     * @return 计算规则列表
     */
    @Override
    public List<CalculationRuleVO> selectCalculationRuleList(CalculationRuleDTO rule) {
        List<CalculationRuleVO> rows = queryWithDataPermission(rule != null && rule.isSkipDataPermission(), "selectCalculationRuleList",
                () -> calculationRuleMapper.selectCalculationRuleList(rule));
        return invoke(rows, false);
    }

    /**
     * 批量组装计算规则及其输入参数响应对象。
     *
     * @param rows 计算规则响应集合
     * @param dataPermission 是否对关联查询启用数据权限；规则输入为当前规则的内部定义，不单独过滤
     * @return 保留原分页集合的计算规则响应集合
     */
    @Override
    protected List<CalculationRuleVO> invoke(List<CalculationRuleVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Map<Long, List<CalculationRuleInputVO>> inputGroups = groupInputs(
                rows.stream().map(CalculationRuleVO::getId).filter(Objects::nonNull).distinct().toList());
        for (CalculationRuleVO row : rows) {
            row.setInputDefinitions(inputGroups.getOrDefault(row.getId(), List.of()));
        }
        return rows;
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
        if (rule == null) {
            return null;
        }
        CalculationRuleVO row = calculationRuleConvert.toVo(rule);
        invoke(List.of(row), false);
        return row;
    }

    /**
     * 仅根据规则编码校验唯一性，不排除当前记录。
     *
     * @param ruleCode 规则编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkRuleCodeUnique(String ruleCode) {
        return calculationRuleMapper.selectByRuleCode(ruleCode) == null;
    }

    /**
     * 校验计算规则定义。
     *
     * @param rule 计算规则
     */
    @Override
    public void validateRule(CalculationRuleDTO rule) {
        CalculationRuleDefinition definition = new CalculationRuleDefinition();
        definition.setRuleCode(rule.getRuleCode());
        definition.setRuleName(rule.getRuleName());
        definition.setExpression(rule.getExpression());
        definition.setInputDefinitions(toInputDefinitions(rule.getInputDefinitions()));
        definition.setResultType(rule.getResultType());
        definition.setDecimalScale(rule.getDecimalScale());
        definition.setStatus(rule.getStatus());
        expressionExecutor.validate(definition);
    }

    /**
     * 新增计算规则及其输入参数。
     *
     * @param request 计算规则请求
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveCalculationRule(CalculationRuleDTO request) {
        CalculationRule rule = prepareRule(request, null);
        rule.setId(null);
        if (!super.save(rule)) {
            return false;
        }
        List<CalculationRuleInput> inputs = buildInputs(rule, request.getInputDefinitions());
        if (!inputs.isEmpty() && !calculationRuleInputService.saveBatch(inputs)) {
            throw new ServiceException("保存计算规则输入参数失败");
        }
        afterCommit(() -> synchronizeRuleCache(rule, inputs));
        return true;
    }

    /**
     * 修改计算规则并全量替换输入参数。
     *
     * @param request 计算规则请求
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCalculationRule(CalculationRuleDTO request) {
        CalculationRule original = request.getId() == null ? null : getById(request.getId());
        if (original == null) {
            throw new ServiceException("待修改的数据不存在");
        }
        CalculationRule rule = prepareRule(request, original);
        if (!super.updateById(rule)) {
            return false;
        }
        calculationRuleInputService.deleteByRuleIds(List.of(rule.getId()));
        List<CalculationRuleInput> inputs = buildInputs(rule, request.getInputDefinitions());
        if (!inputs.isEmpty() && !calculationRuleInputService.saveBatch(inputs)) {
            throw new ServiceException("保存计算规则输入参数失败");
        }
        CalculationRule current = getById(rule.getId());
        afterCommit(() -> {
            if (!Objects.equals(original.getRuleCode(), current.getRuleCode())) {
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
        definition.setStatus(CommonStatus.ENABLED.getCode());
        return toResultVo(expressionExecutor.execute(definition, request.getInput()));
    }

    /**
     * 根据启用的规则编码从 Redis 执行计算。
     *
     * @param ruleCode 规则编码
     * @param input    输入数据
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
        if (ruleIds == null || ruleIds.length == 0) {
            return 0;
        }
        List<Long> ids = Arrays.asList(ruleIds);
        List<CalculationRule> rules = listByIds(ids);
        calculationRuleInputService.deleteByRuleIds(ids);
        if (!removeBatchByIds(ids)) {
            throw new ServiceException("删除计算规则失败");
        }
        afterCommit(() -> rules.forEach(rule -> ruleCache.evict(rule.getRuleCode())));
        return ruleIds.length;
    }

    /**
     * 清空并重新加载全部启用计算规则。
     */
    @Override
    public void reloadEnabledRules() {
        CalculationRuleDTO query = new CalculationRuleDTO();
        query.setStatus(CommonStatus.ENABLED.getCode());
        List<CalculationRuleVO> rows = calculationRuleMapper.selectCalculationRuleList(query);
        Map<Long, List<CalculationRuleInputVO>> inputGroups = groupInputs(
                rows.stream().map(CalculationRuleVO::getId).filter(Objects::nonNull).distinct().toList());
        List<CalculationRule> rules = calculationRuleConvert.toEntityListFromVoList(rows);
        List<CalculationRuleDefinition> definitions = new ArrayList<>();
        for (CalculationRule rule : rules) {
            CalculationRuleDefinition definition = toDefinition(rule,
                    calculationRuleInputConvert.toEntityListFromVoList(inputGroups.getOrDefault(rule.getId(), List.of())));
            expressionExecutor.validate(definition);
            definitions.add(definition);
        }
        ruleCache.clear();
        ruleCache.putAll(definitions);
    }

    /**
     * 新增、修改共用的模型转换、唯一性与规则定义校验。
     *
     * @param request 计算规则请求
     * @param original 修改前的实体，新增时为空
     * @return 完成默认值处理和校验的持久化实体
     * @throws ServiceException 规则编码重复时抛出
     */
    private CalculationRule prepareRule(CalculationRuleDTO request, CalculationRule original) {
        CalculationRule rule = calculationRuleConvert.toEntity(request);
        if (!DataType.NUMBER.name().equalsIgnoreCase(rule.getResultType())) {
            rule.setDecimalScale(null);
        } else if (rule.getDecimalScale() == null) {
            rule.setDecimalScale(2);
        }
        if (StringUtils.isEmpty(rule.getStatus())) {
            rule.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        BeanValidators.validateWithException(validator, request);
        if ((original == null || !Objects.equals(original.getRuleCode(), rule.getRuleCode()))
                && !checkRuleCodeUnique(rule.getRuleCode())) {
            throw new ServiceException("规则编码已存在");
        }
        validateRule(request);
        return rule;
    }

    /**
     * 批量查询并按规则标识分组输入参数。
     *
     * @param ruleIds 计算规则标识集合
     * @return 规则标识与输入参数集合映射
     */
    private Map<Long, List<CalculationRuleInputVO>> groupInputs(List<Long> ruleIds) {
        if (ruleIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return calculationRuleInputService.selectByRuleIds(ruleIds).stream()
                .collect(Collectors.groupingBy(CalculationRuleInputVO::getRuleId, LinkedHashMap::new,
                        Collectors.toList()));
    }

    /**
     * 构建待批量保存的输入参数实体。
     *
     * @param rule        所属计算规则
     * @param definitions 输入参数请求集合
     * @return 输入参数实体集合
     */
    private List<CalculationRuleInput> buildInputs(CalculationRule rule, List<CalculationRuleInputDTO> definitions) {
        List<CalculationRuleInputDTO> source = definitions == null ? List.of() : definitions;
        List<CalculationRuleInput> inputs = new ArrayList<>(source.size());
        for (int index = 0; index < source.size(); index++) {
            CalculationRuleInput input = calculationRuleInputConvert.toEntity(source.get(index));
            input.setId(null);
            input.setRuleId(rule.getId());
            input.setRuleCode(rule.getRuleCode());
            input.setRuleName(rule.getRuleName());
            if (!DataType.NUMBER.name().equalsIgnoreCase(input.getInputType())) {
                input.setDecimalScale(null);
            } else if (input.getDecimalScale() == null) {
                input.setDecimalScale(2);
            }
            input.setOrderNum(index + 1);
            input.setStatus(StringUtils.isEmpty(input.getStatus()) ? CommonStatus.ENABLED.getCode() : input.getStatus());
            inputs.add(input);
        }
        return inputs;
    }

    /**
     * 根据规则状态写入或删除缓存。
     *
     * @param rule   计算规则
     * @param inputs 输入参数集合
     */
    private void synchronizeRuleCache(CalculationRule rule, List<CalculationRuleInput> inputs) {
        if (rule != null && CommonStatus.ENABLED.getCode().equals(rule.getStatus())) {
            ruleCache.put(toDefinition(rule, inputs));
        } else if (rule != null) {
            ruleCache.evict(rule.getRuleCode());
        }
    }

    /**
     * 将数据库实体转换为公共缓存定义。
     *
     * @param rule   数据库计算规则
     * @param inputs 输入参数实体集合
     * @return 公共缓存定义
     */
    private CalculationRuleDefinition toDefinition(CalculationRule rule, List<CalculationRuleInput> inputs) {
        CalculationRuleDefinition definition = new CalculationRuleDefinition();
        definition.setRuleCode(rule.getRuleCode());
        definition.setRuleName(rule.getRuleName());
        definition.setExpression(rule.getExpression());
        definition.setInputDefinitions(inputs.stream().map(input -> createInputDefinition(input.getInputName(),
                input.getInputLabel(), input.getInputType(), input.getDecimalScale(), input.getRequired(),
                input.getDefaultValue())).toList());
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
        return inputs == null ? List.of() : inputs.stream().map(input -> createInputDefinition(input.getInputName(),
                input.getInputLabel(), input.getInputType(), input.getDecimalScale(), input.getRequired(),
                input.getDefaultValue())).toList();
    }

    /**
     * 创建公共输入参数定义。
     *
     * @param name         变量名
     * @param label        显示名称
     * @param type         数据类型
     * @param decimalScale 数字输入值小数位数
     * @param required     是否必填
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
