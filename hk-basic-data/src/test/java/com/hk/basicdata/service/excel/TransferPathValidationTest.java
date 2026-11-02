package com.hk.basicdata.service.excel;

import com.hk.basicdata.convert.TransferPathConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.TransferPath;
import com.hk.basicdata.domain.dto.TransferPathDTO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.PlanLocationMapper;
import com.hk.basicdata.service.ITransferPathService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.REFERENCES;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 转运路径字段边界和批次关联预加载测试。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
class TransferPathValidationTest {

    /**
     * 验证必填、精度、批量范围、日期及状态约束。
     */
    @Test
    void validatesRouteBoundaries() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            TransferPathDTO dto = validDto();
            assertTrue(validator.validate(dto).isEmpty());
            dto.setToPlanLocation("from ");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setToPlanLocation("TO");
            dto.setTransitTimeDays(BigDecimal.ZERO);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setTransitTimeDays(new BigDecimal("0.00001"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setTransitTimeDays(new BigDecimal("99999.9999"));
            dto.setMinTransferQty(new BigDecimal("9999999999999999.9999"));
            dto.setMaxTransferQty(new BigDecimal("9999999999999999.9998"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setMaxTransferQty(dto.getMinTransferQty());
            assertTrue(validator.validate(dto).isEmpty());
            dto.setUnitTransferCost(new BigDecimal("-0.0001"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setUnitTransferCost(null);
            dto.setEffectiveFrom(LocalDate.of(2026, 10, 30));
            dto.setEffectiveTo(LocalDate.of(2026, 10, 29));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setEffectiveTo(dto.getEffectiveFrom());
            assertTrue(validator.validate(dto).isEmpty());
            dto.setStatus("UNKNOWN");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setStatus("0");
            dto.setItemCode(" ");
            assertFalse(validator.validate(dto).isEmpty());
        }
    }

    /**
     * 验证双地点只合并查询一次、快照来自数据库且批次缓存互不共享。
     */
    @Test
    void preloadsRelationsAndRejectsInvalidReferences() {
        var business = mock(ITransferPathService.class);
        var items = mock(ItemMapper.class);
        var locations = mock(PlanLocationMapper.class);
        var converter = Mappers.getMapper(TransferPathConvert.class);
        var excel = new TransferPathExcelService(business, converter);
        ReflectionTestUtils.setField(excel, "itemMapper", items);
        ReflectionTestUtils.setField(excel, "locationMapper", locations);
        Item item = new Item();
        item.setId(3L);
        item.setItemCode("ITEM");
        item.setItemName("数据库物料");
        PlanLocation from = new PlanLocation();
        from.setId(1L);
        from.setPlanLocationCode("FROM");
        from.setLocationName("数据库来源地点");
        PlanLocation to = new PlanLocation();
        to.setId(2L);
        to.setPlanLocationCode("TO");
        to.setLocationName("数据库终点地点");
        when(items.selectList(any())).thenReturn(List.of(item));
        when(locations.selectList(any())).thenReturn(List.of(from, to));
        TransferPath first = converter.toEntity(validDto());
        first.setFromPlanLocation("from");
        first.setItemName("伪造名称");
        TransferPath second = converter.toEntity(validDto());
        var data = List.of(first, second);
        var batch = new ImportValidationContext<>(0, false, "test", data);
        excel.prepareValidation(batch);
        List<String> errors = new ArrayList<>();
        excel.validateForeignKey(first, batch, errors);
        assertTrue(errors.isEmpty());
        assertEquals(1L, first.getFromPlanLocationId());
        assertEquals("FROM", first.getFromPlanLocation());
        assertEquals("数据库来源地点", first.getFromPlanLocationName());
        assertEquals("数据库物料", first.getItemName());
        second.setToPlanLocation("FROM");
        excel.validateForeignKey(second, batch, errors);
        assertTrue(errors.contains("来源计划地点与终点计划地点不能相同"));
        errors.clear();
        second.setToPlanLocation("MISSING");
        second.setItemCode("MISSING");
        excel.validateForeignKey(second, batch, errors);
        assertEquals(2, errors.size());
        var isolated = new ImportValidationContext<TransferPath>(0, false, "test", List.of());
        assertTrue(isolated.getCache(REFERENCES, PlanLocation.class).isEmpty());
        verify(items, times(1)).selectList(any());
        verify(locations, times(1)).selectList(any());
        verifyNoMoreInteractions(items, locations, business);
        assertThrows(ServiceException.class, () -> excel.prepareValidation(
                new ImportValidationContext<>(0, true, "test", data)));
    }

    /**
     * 创建所有可选值为空的合法路径请求。
     *
     * @return 合法请求
     */
    private TransferPathDTO validDto() {
        TransferPathDTO dto = new TransferPathDTO();
        dto.setFromPlanLocation("FROM");
        dto.setToPlanLocation("TO");
        dto.setItemCode("ITEM");
        dto.setTransitTimeDays(BigDecimal.ONE);
        dto.setStatus("0");
        return dto;
    }
}
