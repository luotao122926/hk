package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.PlanParameterConvert;
import com.hk.basicdata.domain.PlanParameter;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.dto.PlanParameterDTO;
import com.hk.basicdata.mapper.PlanUnitMapper;
import com.hk.basicdata.service.IPlanParameterService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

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
        PlanParameterExcelService service = new PlanParameterExcelService();
        ReflectionTestUtils.setField(service, "planUnitMapper", mapper);
        ReflectionTestUtils.setField(service, "planParameterService", persistence);
        ReflectionTestUtils.setField(service, "planParameterConvert", Mappers.getMapper(PlanParameterConvert.class));
        PlanParameter row = new PlanParameter();
        row.setPlanUnitId(8L);
        List<PlanParameter> rows = List.of(row);
        var validationData = new ValidationData<PlanUnit, PlanParameter, Void, Void>();
        service.prepareValidation(rows, true, "admin", validationData);
        var context = new ImportValidationContext<>(2, true, "admin", rows, validationData);
        List<String> errors = new ArrayList<>();
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        service.validateForeignKey(row, context, errors);
        service.validateUniqueness(row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(8L, row.getPlanUnitId());
        assertEquals(3L, row.getId());
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        assertFalse(errors.isEmpty());
        errors.clear();
        service.validateUniqueness(row, new ImportValidationContext<>(2, false, "admin", rows, validationData), errors);
        assertTrue(errors.contains("计划单元标识已存在"));
        verify(mapper, times(1)).selectList(any());
        verify(persistence, times(1)).list(any(Wrapper.class));
        verifyNoMoreInteractions(mapper, persistence);
    }
}

