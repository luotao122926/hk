package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.PlanUnitConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.PlanLocationMapper;
import com.hk.basicdata.service.IPlanUnitService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 计划单元组合唯一性、默认主键与来源快照测试。
 *
 * @author hk
 * @date 2026-10-28 12:50:00
 */
class PlanUnitValidationTest {

    /**
     * 导入按物料与地点组合更新，关联查询只发生在预加载阶段。
     */
    @Test
    void importsByItemAndLocationAndPreservesPrimaryKey() {
        ItemMapper itemMapper = mock(ItemMapper.class);
        PlanLocationMapper locationMapper = mock(PlanLocationMapper.class);
        IPlanUnitService persistence = mock(IPlanUnitService.class);
        Item material = new Item();
        material.setId(10L);
        material.setItemCode("I1");
        material.setItemName("物料");
        PlanLocation location = new PlanLocation();
        location.setId(20L);
        location.setPlanLocationCode("L1");
        location.setLocationName("地点");
        PlanUnit original = new PlanUnit();
        original.setId(30L);
        original.setItemCode("I1");
        original.setPlanLocationCode("L1");
        when(itemMapper.selectList(any())).thenReturn(List.of(material));
        when(locationMapper.selectList(any())).thenReturn(List.of(location));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(original));
        PlanUnitExcelService service = new PlanUnitExcelService(persistence, Mappers.getMapper(PlanUnitConvert.class));
        ReflectionTestUtils.setField(service, "itemMapper", itemMapper);
        ReflectionTestUtils.setField(service, "planLocationMapper", locationMapper);
        PlanUnit row = new PlanUnit();
        row.setItemCode("i1");
        row.setPlanLocationCode("l1");
        List<PlanUnit> rows = List.of(row);

        var validationData = new ImportValidationContext<>(0, true, "admin", rows);
        service.prepareValidation(validationData);
        var context = new ImportValidationContext<>(2, true, "admin", rows, validationData);
        List<String> errors = new ArrayList<>();
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        service.validateForeignKey(row, context, errors);
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(30L, row.getId());
        assertEquals(10L, row.getItemId());
        assertEquals("物料", row.getItemName());
        assertEquals(20L, row.getPlanLocationId());
        assertEquals("地点", row.getPlanLocationName());
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        assertFalse(errors.isEmpty());
        errors.clear();
        row.setPlanLocationCode("MISSING");
        service.validateForeignKey(row, context, errors);
        assertTrue(errors.contains("计划地点代码不存在"));
        errors.clear();
        PlanUnit fresh = new PlanUnit();
        fresh.setItemCode("I1");
        fresh.setPlanLocationCode("NEW");
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", fresh, context, errors);
        assertTrue(errors.isEmpty());
        assertNull(fresh.getId());
        verify(itemMapper, times(1)).selectList(any());
        verify(locationMapper, times(1)).selectList(any());
        verify(persistence, times(1)).list(any(Wrapper.class));
        verifyNoMoreInteractions(itemMapper, locationMapper, persistence);
    }
}
