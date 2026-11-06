package com.hk.system.calculation.service.impl;

import com.github.pagehelper.Page;
import com.hk.common.calculation.cache.CalculationRuleRedisCache;
import com.hk.common.calculation.model.CalculationRuleDefinition;
import com.hk.common.calculation.service.CalculationExpressionExecutor;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.system.calculation.convert.CalculationRuleConvert;
import com.hk.system.calculation.convert.CalculationRuleInputConvert;
import com.hk.system.calculation.domain.CalculationRule;
import com.hk.system.calculation.domain.CalculationRuleInput;
import com.hk.system.calculation.domain.dto.CalculationRuleDTO;
import com.hk.system.calculation.domain.dto.CalculationRuleInputDTO;
import com.hk.system.calculation.domain.vo.CalculationRuleInputVO;
import com.hk.system.calculation.domain.vo.CalculationRuleVO;
import com.hk.system.calculation.mapper.CalculationRuleMapper;
import com.hk.system.calculation.service.ICalculationRuleInputService;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 计算规则的分页组装、服务校验及事务提交后缓存同步回归测试。
 *
 * @author hk
 * @date 2026-11-04 15:00:00
 */
class CalculationRuleServiceImplTest {

    /**
     * 待验证的计算规则服务。
     */
    private CalculationRuleServiceImpl service;

    /**
     * 模拟规则持久化接口。
     */
    private CalculationRuleMapper mapper;

    /**
     * 模拟输入参数业务服务。
     */
    private ICalculationRuleInputService inputService;

    /**
     * 模拟计算表达式执行器。
     */
    private CalculationExpressionExecutor executor;

    /**
     * 模拟计算规则缓存。
     */
    private CalculationRuleRedisCache cache;

    /**
     * 用于验证内部调用同样执行字段约束的校验工厂。
     */
    private ValidatorFactory validatorFactory;

    /**
     * 初始化真实模型转换器和字段校验器，隔离数据库与 Redis 操作。
     */
    @BeforeEach
    void setUp() {
        service = spy(new CalculationRuleServiceImpl());
        mapper = mock(CalculationRuleMapper.class);
        inputService = mock(ICalculationRuleInputService.class);
        executor = mock(CalculationExpressionExecutor.class);
        cache = mock(CalculationRuleRedisCache.class);
        validatorFactory = Validation.buildDefaultValidatorFactory();
        ReflectionTestUtils.setField(service, "calculationRuleMapper", mapper);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "calculationRuleInputService", inputService);
        ReflectionTestUtils.setField(service, "calculationRuleConvert", Mappers.getMapper(CalculationRuleConvert.class));
        ReflectionTestUtils.setField(service, "calculationRuleInputConvert", Mappers.getMapper(CalculationRuleInputConvert.class));
        ReflectionTestUtils.setField(service, "expressionExecutor", executor);
        ReflectionTestUtils.setField(service, "ruleCache", cache);
        ReflectionTestUtils.setField(service, "validator", validatorFactory.getValidator());
    }

    /**
     * 释放事务线程状态与校验器资源，避免污染其他测试。
     */
    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
        validatorFactory.close();
    }

    /**
     * 输入定义一次批量查询并原位回填，不丢失原分页集合及总数。
     */
    @Test
    void preservesPageWhenAssemblingInputs() {
        Page<CalculationRuleVO> rows = new Page<>(2, 10);
        rows.setTotal(37);
        CalculationRuleVO first = new CalculationRuleVO();
        first.setId(1L);
        CalculationRuleVO second = new CalculationRuleVO();
        second.setId(2L);
        rows.addAll(List.of(first, second));
        CalculationRuleInputVO input = new CalculationRuleInputVO();
        input.setRuleId(1L);
        input.setInputName("quantity");
        when(inputService.selectByRuleIds(List.of(1L, 2L))).thenReturn(List.of(input));

        assertSame(rows, service.invoke(rows, false));
        assertEquals(37, rows.getTotal());
        assertEquals(2, rows.getPageNum());
        assertEquals(List.of(input), first.getInputDefinitions());
        assertTrue(second.getInputDefinitions().isEmpty());
        verify(inputService).selectByRuleIds(List.of(1L, 2L));
    }

    /**
     * 服务内部直接新增也需要唯一性校验，重复时不能进入持久化或缓存同步。
     */
    @Test
    void rejectsDuplicateCodeBeforeSaving() {
        when(mapper.selectByRuleCode("RULE_A")).thenReturn(new CalculationRuleVO());

        assertThrows(ServiceException.class, () -> service.saveCalculationRule(createRequest()));
        verify(mapper, never()).insert(any(CalculationRule.class));
        verifyNoInteractions(inputService, cache);
    }

    /**
     * 不经过 Controller 的内部保存调用同样拒绝非法字段和嵌套输入定义。
     */
    @Test
    void validatesFieldsForInternalSaveCalls() {
        CalculationRuleDTO request = createRequest();
        CalculationRuleInputDTO input = new CalculationRuleInputDTO();
        input.setInputName("1invalid");
        input.setInputLabel("非法变量");
        input.setInputType("NUMBER");
        request.setInputDefinitions(List.of(input));

        assertThrows(ConstraintViolationException.class, () -> service.saveCalculationRule(request));
        verifyNoInteractions(mapper, inputService, cache, executor);
    }

    /**
     * 修改保留原编码时不重复查询唯一性，改为新编码时必须检查冲突。
     */
    @Test
    void checksUniquenessOnlyWhenCodeChanges() {
        CalculationRuleDTO request = createRequest();
        request.setId(5L);
        CalculationRule original = new CalculationRule();
        original.setId(5L);
        original.setRuleCode("RULE_A");
        doReturn(original).when(service).getById(5L);
        when(mapper.updateById(any(CalculationRule.class))).thenReturn(0);

        service.updateCalculationRule(request);
        verify(mapper, never()).selectByRuleCode(anyString());

        request.setRuleCode("RULE_B");
        when(mapper.selectByRuleCode("RULE_B")).thenReturn(new CalculationRuleVO());
        assertThrows(ServiceException.class, () -> service.updateCalculationRule(request));
        verify(mapper).selectByRuleCode("RULE_B");
    }

    /**
     * 新增批量保存输入快照，并只在数据库事务提交后发布缓存。
     */
    @Test
    void savesInputsAndCachesOnlyAfterCommit() {
        CalculationRuleDTO request = createRequest();
        CalculationRuleInputDTO input = new CalculationRuleInputDTO();
        input.setInputName("quantity");
        input.setInputLabel("数量");
        input.setInputType("NUMBER");
        request.setInputDefinitions(List.of(input));
        when(mapper.insert(any(CalculationRule.class))).thenAnswer(invocation -> {
            invocation.getArgument(0, CalculationRule.class).setId(9L);
            return 1;
        });
        when(inputService.saveBatch(anyCollection())).thenAnswer(invocation -> {
            Object batch = invocation.getArgument(0);
            assertTrue(batch instanceof List<?>);
            CalculationRuleInput savedInput = (CalculationRuleInput) ((List<?>) batch).get(0);
            assertEquals(9L, savedInput.getRuleId());
            assertEquals("RULE_A", savedInput.getRuleCode());
            assertEquals("测试规则", savedInput.getRuleName());
            assertEquals(2, savedInput.getDecimalScale());
            assertEquals(CommonStatus.ENABLED.getCode(), savedInput.getStatus());
            return true;
        });
        TransactionSynchronizationManager.initSynchronization();

        assertTrue(service.saveCalculationRule(request));
        verify(executor).validate(any(CalculationRuleDefinition.class));
        verifyNoInteractions(cache);
        TransactionSynchronizationManager.getSynchronizations().forEach(synchronization -> synchronization.afterCommit());
        verify(cache).put(any(CalculationRuleDefinition.class));
    }

    /**
     * 输入参数保存失败时抛出异常，由业务事务回滚，且不注册缓存发布。
     */
    @Test
    void throwsWhenInputBatchCannotBeSaved() {
        CalculationRuleDTO request = createRequest();
        CalculationRuleInputDTO input = new CalculationRuleInputDTO();
        input.setInputName("quantity");
        input.setInputLabel("数量");
        input.setInputType("NUMBER");
        request.setInputDefinitions(List.of(input));
        when(mapper.insert(any(CalculationRule.class))).thenAnswer(invocation -> {
            invocation.getArgument(0, CalculationRule.class).setId(9L);
            return 1;
        });
        when(inputService.saveBatch(anyCollection())).thenReturn(false);
        TransactionSynchronizationManager.initSynchronization();

        assertThrows(ServiceException.class, () -> service.saveCalculationRule(request));
        assertTrue(TransactionSynchronizationManager.getSynchronizations().isEmpty());
        verifyNoInteractions(cache);
    }

    /**
     * 空分页集合和空删除请求不触发关联数据库查询。
     */
    @Test
    void skipsDatabaseOperationsForEmptyCollections() {
        List<CalculationRuleVO> rows = List.of();
        assertSame(rows, service.invoke(rows, false));
        assertEquals(0, service.deleteCalculationRuleByIds(new Long[0]));
        verifyNoInteractions(mapper, inputService, cache);
    }

    /**
     * 创建满足字段约束的规则请求，供保存与修改场景复用。
     *
     * @return 合法计算规则请求
     */
    private CalculationRuleDTO createRequest() {
        CalculationRuleDTO request = new CalculationRuleDTO();
        request.setRuleCode("RULE_A");
        request.setRuleName("测试规则");
        request.setExpression("1 + 2");
        request.setResultType("NUMBER");
        return request;
    }
}
