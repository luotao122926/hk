package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.basicdata.convert.PlanParameterConvert;
import com.hk.basicdata.domain.PlanParameter;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.dto.PlanParameterDTO;
import com.hk.basicdata.mapper.PlanUnitMapper;
import com.hk.basicdata.service.IPlanParameterService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import jakarta.validation.Validation;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 计划参数约束及批量导入关联校验测试。
 *
 * @author hk
 * @date 2026-10-28 14:00:00
 */
class PlanningValidationTest {

    /**
     * 验证英文枚举、固定批量、安全库存互斥及四位小数约束。
     */
    @Test
    void validatesRulesAndPrecision() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            PlanParameterDTO row = new PlanParameterDTO();
            row.setPlanUnitId(8L);
            row.setLotSizeRule("LFL");
            row.setPlanBucketGranularity("DAY");
            assertTrue(validator.validate(row).isEmpty());
            row.setLotSizeRule("FOQ");
            assertFalse(validator.validate(row).isEmpty());
            row.setLotSizeBase(new BigDecimal("12.3456"));
            assertTrue(validator.validate(row).isEmpty());
            row.setLotSizeMax(new BigDecimal("10"));
            assertFalse(validator.validate(row).isEmpty());
            row.setLotSizeMax(new BigDecimal("20"));
            row.setSafetyStockLevel(BigDecimal.ONE);
            row.setSafetyCoverageDays(3);
            assertFalse(validator.validate(row).isEmpty());
            row.setSafetyStockLevel(BigDecimal.ZERO);
            assertTrue(validator.validate(row).isEmpty());
            row.setHoldingCostRate(new BigDecimal("0.12345"));
            assertFalse(validator.validate(row).isEmpty());
            row.setHoldingCostRate(null);
            row.setPlanBucketGranularity("日");
            assertFalse(validator.validate(row).isEmpty());
        }
    }

    /**
     * 导入关联与数据库唯一性均使用批次缓存，允许更新时回填主键。
     */
    @Test
    void validatesImportWithoutPerRowQueries() {
        PlanUnitMapper mapper = mock(PlanUnitMapper.class);
        IPlanParameterService persistence = mock(IPlanParameterService.class);
        PlanUnit unit = new PlanUnit();
        unit.setId(8L);
        PlanParameter existing = new PlanParameter();
        existing.setId(3L);
        existing.setPlanUnitId(8L);
        when(mapper.selectList(any())).thenReturn(List.of(unit));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(existing));
        PlanParameterExcelService service = new PlanParameterExcelService(persistence, Mappers.getMapper(PlanParameterConvert.class));
        ReflectionTestUtils.setField(service, "planUnitMapper", mapper);
        PlanParameter row = new PlanParameter();
        row.setPlanUnitId(8L);
        List<PlanParameter> rows = List.of(row);

        var validationData = new ImportValidationContext<>(0, true, "admin", rows);
        service.prepareValidation(validationData);
        var context = new ImportValidationContext<>(2, true, "admin", rows, validationData);
        List<String> errors = new ArrayList<>();
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        service.validateForeignKey(row, context, errors);
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(8L, row.getPlanUnitId());
        assertEquals(3L, row.getId());
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        assertFalse(errors.isEmpty());
        errors.clear();
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, new ImportValidationContext<>(2, false, "admin", rows, validationData), errors);
        assertTrue(errors.contains("计划单元标识已存在"));
        verify(mapper, times(1)).selectList(any());
        verify(persistence, times(1)).list(any(Wrapper.class));
        verifyNoMoreInteractions(mapper, persistence);
    }

    /**
     * 大批次汇总关联与已有记录后才整理索引，每张表按五百条分片而非逐行查询。
     */
    @Test
    void preloadsLargeImportInBatches() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "batch-import-test");
        TableInfoHelper.initTableInfo(assistant, PlanUnit.class);
        TableInfoHelper.initTableInfo(assistant, PlanParameter.class);
        PlanUnitMapper mapper = mock(PlanUnitMapper.class);
        IPlanParameterService persistence = mock(IPlanParameterService.class);
        when(mapper.selectList(any())).thenAnswer(invocation -> {
            AbstractWrapper<?, ?, ?> wrapper = invocation.getArgument(0);
            wrapper.getSqlSegment();
            return wrapper.getParamNameValuePairs().values().stream().map(value -> {
                PlanUnit unit = new PlanUnit();
                unit.setId(Long.class.cast(value));
                return unit;
            }).toList();
        });
        when(persistence.list(any(Wrapper.class))).thenAnswer(invocation -> {
            AbstractWrapper<?, ?, ?> wrapper = invocation.getArgument(0);
            wrapper.getSqlSegment();
            return wrapper.getParamNameValuePairs().values().stream().map(value -> {
                PlanParameter parameter = new PlanParameter();
                parameter.setPlanUnitId(Long.class.cast(value));
                parameter.setId(10000L + parameter.getPlanUnitId());
                return parameter;
            }).toList();
        });
        PlanParameterExcelService service = new PlanParameterExcelService(persistence, Mappers.getMapper(PlanParameterConvert.class));
        ReflectionTestUtils.setField(service, "planUnitMapper", mapper);
        List<PlanParameter> rows = IntStream.rangeClosed(1, 1201).mapToObj(id -> {
            PlanParameter row = new PlanParameter();
            row.setPlanUnitId((long) id);
            return row;
        }).toList();

        var validationData = new ImportValidationContext<>(0, true, "admin", rows);
        service.prepareValidation(validationData);
        assertEquals(1201, validationData.getCache(SOURCES, PlanUnit.class).size());
        assertEquals(1201, validationData.getCache(EXISTING, PlanParameter.class).size());
        assertEquals(11201L, validationData.getCache(EXISTING, PlanParameter.class).get("1201").getId());
        verify(mapper, times(3)).selectList(any());
        verify(persistence, times(3)).list(any(Wrapper.class));
        verifyNoMoreInteractions(mapper, persistence);
    }
}

