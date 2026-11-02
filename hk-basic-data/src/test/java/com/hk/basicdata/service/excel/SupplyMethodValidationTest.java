package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.SupplyMethodConvert;
import com.hk.basicdata.domain.Bom;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.SupplyMethod;
import com.hk.basicdata.domain.dto.SupplyMethodDTO;
import com.hk.basicdata.mapper.BomMapper;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.PlanLocationMapper;
import com.hk.basicdata.service.ISupplyMethodService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentMatchers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 物料供应方法条件约束与导入批量校验测试。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
class SupplyMethodValidationTest {

    /**
     * 验证制造与采购、调拨的条件必填和互斥规则。
     */
    @Test
    void validatesMethodSpecificFields() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            SupplyMethodDTO dto = validDto();
            assertTrue(validator.validate(dto).isEmpty());
            dto.setMethodType("MK");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setBomVersion("V1");
            dto.setRoutingId("ROUTE");
            dto.setSourceCode(null);
            assertTrue(validator.validate(dto).isEmpty());
            dto.setMethodType("TR");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setSourceCode("SOURCE");
            assertTrue(validator.validate(dto).isEmpty());
            dto.setMethodType("UNKNOWN");
            assertFalse(validator.validate(dto).isEmpty());
        }
    }

    /**
     * 验证批量、产出率、提前期、日期和枚举边界。
     */
    @Test
    void validatesNumericDateAndEnumBoundaries() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            SupplyMethodDTO dto = validDto();
            dto.setLotSizeInc(BigDecimal.ZERO);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setLotSizeInc(new BigDecimal("0.0001"));
            dto.setLotSizeMin(new BigDecimal("2"));
            dto.setLotSizeMax(BigDecimal.ONE);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setLotSizeMax(new BigDecimal("2"));
            dto.setYieldRate(new BigDecimal("1.0001"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setYieldRate(new BigDecimal("0.99999"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setYieldRate(BigDecimal.ZERO);
            dto.setFixedLeadTimeDays(-1);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setFixedLeadTimeDays(null);
            dto.setEffectiveFrom(LocalDate.of(2026, 10, 30));
            dto.setEffectiveTo(LocalDate.of(2026, 10, 29));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setEffectiveTo(dto.getEffectiveFrom());
            assertTrue(validator.validate(dto).isEmpty());
            dto.setDefaultFlag("YES");
            assertFalse(validator.validate(dto).isEmpty());
        }
    }

    /**
     * 验证关联只按批查询，名称与标识取数据库快照，默认方法区分批内和数据库唯一性。
     */
    @Test
    void preloadsRelationsAndIsolatesDefaultChecks() {
        var business = mock(ISupplyMethodService.class);
        var items = mock(ItemMapper.class);
        var locations = mock(PlanLocationMapper.class);
        var boms = mock(BomMapper.class);
        var converter = Mappers.getMapper(SupplyMethodConvert.class);
        var excel = new SupplyMethodExcelService(business, converter);
        ReflectionTestUtils.setField(excel, "itemMapper", items);
        ReflectionTestUtils.setField(excel, "locationMapper", locations);
        ReflectionTestUtils.setField(excel, "bomMapper", boms);
        Item item = new Item();
        item.setId(1L);
        item.setItemCode("ITEM");
        item.setItemName("数据库物料");
        PlanLocation location = new PlanLocation();
        location.setId(2L);
        location.setPlanLocationCode("LOC");
        location.setLocationName("数据库地点");
        Bom bom = new Bom();
        bom.setId(3L);
        bom.setParentMaterialCode("ITEM");
        bom.setVersion("V1");
        when(items.selectList(any())).thenReturn(List.of(item));
        when(locations.selectList(any())).thenReturn(List.of(location));
        when(boms.selectList(any())).thenReturn(List.of(bom));
        SupplyMethod existing = new SupplyMethod();
        existing.setId(4L);
        existing.setItemId(1L);
        when(business.list(ArgumentMatchers.<Wrapper<SupplyMethod>>any())).thenReturn(List.of(existing));
        SupplyMethod first = converter.toEntity(validDto());
        first.setItemCode("item");
        first.setMethodType("MK");
        first.setBomVersion("v1");
        first.setRoutingId("ROUTE");
        first.setSourceCode(null);
        first.setPlanLocationCode("loc");
        first.setDefaultFlag("Y");
        SupplyMethod second = converter.toEntity(validDto());
        second.setDefaultFlag("Y");
        var data = List.of(first, second);
        var batch = new ImportValidationContext<>(0, false, "test", data);
        excel.prepareValidation(batch);
        List<String> errors = new ArrayList<>();
        excel.validateForeignKey(first, batch, errors);
        assertTrue(errors.isEmpty());
        assertEquals("ITEM", first.getItemCode());
        assertEquals("数据库物料", first.getItemName());
        assertEquals(2L, first.getPlanLocationId());
        assertEquals("数据库地点", first.getPlanLocationName());
        var firstContext = new ImportValidationContext<>(2, false, "test", data, batch);
        var secondContext = new ImportValidationContext<>(3, false, "test", data, batch);
        ReflectionTestUtils.invokeMethod(excel, "validateBatchUnique", first, firstContext, errors);
        assertTrue(errors.isEmpty());
        ReflectionTestUtils.invokeMethod(excel, "validateBatchUnique", second, secondContext, errors);
        assertFalse(errors.isEmpty());
        errors.clear();
        excel.validateUniqueness(first, batch, errors);
        assertEquals(1, errors.size());
        first.setDefaultFlag("N");
        errors.clear();
        excel.validateUniqueness(first, batch, errors);
        assertTrue(errors.isEmpty());
        assertNull(excel.getBatchUniqueValue(first, batch));
        var isolated = new ImportValidationContext<>(2, false, "test", data);
        assertTrue(isolated.getUniqueCache("batch_unique").isEmpty());
        verify(items, times(1)).selectList(any());
        verify(locations, times(1)).selectList(any());
        verify(boms, times(1)).selectList(any());
        verify(business, times(1)).list(ArgumentMatchers.<Wrapper<SupplyMethod>>any());
        verifyNoMoreInteractions(items, locations, boms, business);
        assertThrows(ServiceException.class, () -> excel.prepareValidation(
                new ImportValidationContext<>(0, true, "test", data)));
    }

    /**
     * 创建合法的采购方法请求。
     *
     * @return 合法请求
     */
    private SupplyMethodDTO validDto() {
        SupplyMethodDTO dto = new SupplyMethodDTO();
        dto.setItemCode("ITEM");
        dto.setMethodType("PU");
        dto.setSourceCode("SOURCE");
        dto.setLotSizeMin(BigDecimal.ZERO);
        dto.setLotSizeInc(BigDecimal.ONE);
        dto.setLotSizeMax(BigDecimal.TEN);
        dto.setYieldRate(BigDecimal.ONE);
        dto.setDefaultFlag("N");
        dto.setStatus("0");
        return dto;
    }
}
