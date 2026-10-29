package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.InventoryBalanceConvert;
import com.hk.basicdata.domain.InventoryBalance;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.mapper.PlanUnitMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IInventoryBalanceService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import com.hk.common.security.utils.DictUtils;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 库存导入关联预取、规范化及更新识别测试。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
class InventoryImportTest {

    /**
     * 验证空组织自动回填后按自然键识别更新，逐行校验不查询数据库。
     */
    @Test
    void fillsReferencesBeforeValidationAndReusesBatchQueries() {
        var units = mock(PlanUnitMapper.class);
        var warehouses = mock(WarehouseMapper.class);
        var persistence = mock(IInventoryBalanceService.class);
        PlanUnit unit = new PlanUnit();
        unit.setId(1L);
        unit.setItemCode("ITEM");
        unit.setItemName("物料");
        Warehouse warehouse = new Warehouse();
        warehouse.setId(2L);
        warehouse.setWarehouseCode("WH");
        warehouse.setWarehouseName("仓库");
        warehouse.setOrgCode("ORG");
        InventoryBalance original = new InventoryBalance();
        original.setId(3L);
        original.setPlanUnitId(1L);
        original.setWarehouseCode("WH");
        original.setOrgCode("ORG");
        original.setLotNo("");
        when(units.selectList(any())).thenReturn(List.of(unit));
        when(warehouses.selectList(any())).thenReturn(List.of(warehouse));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(original));
        InventoryBalanceExcelService service = new InventoryBalanceExcelService();
        ReflectionTestUtils.setField(service, "planUnitMapper", units);
        ReflectionTestUtils.setField(service, "warehouseMapper", warehouses);
        ReflectionTestUtils.setField(service, "inventoryBalanceService", persistence);
        ReflectionTestUtils.setField(service, "inventoryBalanceConvert", Mappers.getMapper(InventoryBalanceConvert.class));
        InventoryBalance row = new InventoryBalance();
        row.setPlanUnitId(1L);
        row.setWarehouseCode("wh");
        row.setInventoryType("GOOD");
        row.setOnHandQty(BigDecimal.TEN);
        row.setAllocatedQty(BigDecimal.ONE);
        var data = List.of(row);
        var validationData = new ValidationData<PlanUnit, InventoryBalance, Void, Warehouse>();
        try (var dictionaries = mockStatic(DictUtils.class);
             var factory = Validation.buildDefaultValidatorFactory()) {
            dictionaries.when(() -> DictUtils.getRequiredDictValues("inventory_type")).thenReturn(Set.of("GOOD"));
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            service.prepareValidation(data, true, "admin", validationData);
            assertEquals("物料", row.getItemName());
            assertEquals("仓库", row.getWarehouseName());
            assertEquals("ORG", row.getOrgCode());
            var context = new ImportValidationContext<>(2, true, "admin", data, validationData);
            var errors = new ArrayList<String>();
            service.validateFieldLegal(row, context, errors);
            ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
            service.validateForeignKey(row, context, errors);
            service.validateUniqueness(row, context, errors);
            assertTrue(errors.isEmpty(), errors.toString());
            assertEquals(3L, row.getId());
            ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
            assertFalse(errors.isEmpty());
            errors.clear();
            row.setWarehouseCode("MISSING");
            service.validateForeignKey(row, context, errors);
            assertFalse(errors.isEmpty());
            verify(units).selectList(any());
            verify(warehouses).selectList(any());
            verify(persistence).list(any(Wrapper.class));
            verifyNoMoreInteractions(units, warehouses, persistence);
        }
    }
}
