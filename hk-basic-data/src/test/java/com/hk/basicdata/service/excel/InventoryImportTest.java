package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.InventoryBalanceConvert;
import com.hk.basicdata.domain.InventoryBalance;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.dto.InventoryBalanceDTO;
import com.hk.basicdata.domain.excel.InventoryBalanceExcel;
import com.hk.basicdata.enums.InventoryType;
import com.hk.basicdata.mapper.PlanUnitMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IInventoryBalanceService;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.security.utils.DictUtils;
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
        InventoryBalanceExcelService service = new InventoryBalanceExcelService(persistence, Mappers.getMapper(InventoryBalanceConvert.class));
        ReflectionTestUtils.setField(service, "planUnitMapper", units);
        ReflectionTestUtils.setField(service, "warehouseMapper", warehouses);
        InventoryBalance row = new InventoryBalance();
        row.setPlanUnitId(1L);
        row.setWarehouseCode("wh");
        row.setInventoryType("GOOD");
        row.setOnHandQty(BigDecimal.TEN);
        row.setAllocatedQty(BigDecimal.ONE);
        var data = List.of(row);

        try (var dictionaries = mockStatic(DictUtils.class);
             var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var validationData = new ImportValidationContext<>(0, true, "admin", data);
            service.prepareValidation(validationData);
            assertEquals("物料", row.getItemName());
            assertEquals("仓库", row.getWarehouseName());
            assertEquals("ORG", row.getOrgCode());
            var context = new ImportValidationContext<>(2, true, "admin", data, validationData);
            var errors = new ArrayList<String>();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
            service.validateForeignKey(row, context, errors);
            ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, context, errors);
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
            dictionaries.verifyNoInteractions();
        }
    }

    /**
     * 库存类型的编码、中文 Excel 值和接口约束保持一致，非法值不能通过导入校验。
     *
     * @throws Exception Excel 字段无法读取时抛出
     */
    @Test
    void validatesInventoryEnumAndConvertsExcelValues() throws Exception {
        var field = InventoryBalanceExcel.class.getDeclaredField("inventoryType");
        Excel excel = field.getAnnotation(Excel.class);
        EnumExcelConverter converter = new EnumExcelConverter();
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            InventoryBalanceDTO dto = new InventoryBalanceDTO();
            for (InventoryType type : InventoryType.values()) {
                dto.setInventoryType(type.getCode());
                assertTrue(validator.validateProperty(dto, "inventoryType").isEmpty());
                assertEquals(type.getValue(), converter.exportValue(type.getCode(), field, excel));
                assertEquals(type.getCode(), converter.importValue(type.getValue(), field, excel));
                assertEquals(type.getCode(), converter.importValue(type.getCode(), field, excel));
            }
            dto.setInventoryType("UNKNOWN");
            assertFalse(validator.validateProperty(dto, "inventoryType").isEmpty());
            var service = new InventoryBalanceExcelService(mock(IInventoryBalanceService.class),
                    Mappers.getMapper(InventoryBalanceConvert.class));
            ReflectionTestUtils.setField(service, "validator", validator);
            InventoryBalance row = new InventoryBalance();
            row.setPlanUnitId(1L);
            row.setOnHandQty(BigDecimal.ONE);
            row.setAllocatedQty(BigDecimal.ZERO);
            row.setInventoryType("UNKNOWN");
            var errors = new ArrayList<String>();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row,
                    new ImportValidationContext<>(2, false, "admin", List.of(row)), errors);
            assertTrue(errors.contains("库存类型只能为良品、待检或冻结"));
            assertEquals("0", row.getStatus());
        }
    }
}
