package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.basicdata.convert.EquipmentConvert;
import com.hk.basicdata.convert.ItemSpecificationConvert;
import com.hk.basicdata.domain.Equipment;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSpecification;
import com.hk.basicdata.domain.excel.ItemSpecificationExcel;
import com.hk.basicdata.service.IEquipmentService;
import com.hk.basicdata.service.IItemService;
import com.hk.basicdata.service.IItemSpecificationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.ImportLogService;
import jakarta.validation.Validation;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

/**
 * 验证业务服务通过父类复用 DTO 字段校验及外键填充顺序。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
class ExcelFieldValidationTest {

    /**
     * 没有字段校验重写的设备导入仍执行 DTO 必填约束，并保留显式传入的非法状态供校验。
     */
    @Test
    void validatesDtoFieldsWithoutBusinessOverride() {
        var persistence = mock(IEquipmentService.class);
        var service = new EquipmentExcelService(persistence, Mappers.getMapper(EquipmentConvert.class));
        Equipment row = new Equipment();
        var context = new ImportValidationContext<>(2, false, "admin", List.of(row));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            List<String> errors = new ArrayList<>();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            assertTrue(errors.contains("设备代码不能为空"));
            assertTrue(errors.contains("到货时间不能为空"));
            assertEquals("0", row.getStatus());
            row.setEquipmentCode("EQ001");
            row.setEquipmentName("设备");
            row.setArrivalTime(LocalDateTime.of(2026, 10, 30, 0, 0));
            errors.clear();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            assertTrue(errors.isEmpty(), errors.toString());
            row.setStatus("INVALID");
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            assertFalse(errors.isEmpty());
            assertEquals("INVALID", row.getStatus());
            verifyNoInteractions(persistence);
        }
    }

    /**
     * 完整导入先填充物料标识，再校验 DTO 必填约束，避免关联编码有效却因标识未填而失败。
     */
    @Test
    void fillsForeignKeyBeforeCommonFieldValidation() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), "excel-fields"),
                ItemSpecification.class);
        var persistence = mock(IItemSpecificationService.class);
        var items = mock(IItemService.class);
        var service = new ItemSpecificationExcelService(persistence,
                Mappers.getMapper(ItemSpecificationConvert.class));
        Item item = new Item();
        item.setId(7L);
        item.setItemCode("ITEM");
        when(items.list(any(Wrapper.class))).thenReturn(List.of(item));
        ReflectionTestUtils.setField(service, "itemService", items);
        ReflectionTestUtils.setField(service, "importLogService", mock(ImportLogService.class));
        ItemSpecificationExcel row = new ItemSpecificationExcel();
        row.setItemCode("ITEM");
        row.setSpecification("尺寸");
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var result = service.importData(List.of(row), false, "admin");
            assertEquals(0, result.getErrorCount(), result.getErrorLog());
            assertEquals(1, result.getSuccessCount());
            verify(persistence).saveBatch(argThat(rows -> rows.size() == 1
                    && rows.iterator().next().getItemId().equals(7L)));
            verify(persistence, never()).updateBatchById(anyCollection());
            verify(items).list(any(Wrapper.class));
        }
    }
}
