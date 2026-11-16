package com.hk.basicdata.calendar.service.excel;

import com.hk.basicdata.calendar.convert.ShiftRuleConvert;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.service.IShiftRuleService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Validation;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证班次编码的导入批内重复和已有编码重复，避免绕过新增唯一校验。
 *
 * @author hk
 * @date 2026-11-11 10:30:00
 */
class ShiftRuleExcelServiceTest {

    /**
     * 大小写和尾部空白不同的相同编码仍判定为批内重复。
     */
    @Test
    void rejectsDuplicateCodesWithinBatch() {
        var business = mock(IShiftRuleService.class);
        var service = new ShiftRuleExcelService(business, Mappers.getMapper(ShiftRuleConvert.class));
        var first = new ShiftRule();
        first.setShiftCode("DAY");
        var second = new ShiftRule();
        second.setShiftCode("day ");
        var batch = new ImportValidationContext<>(1, false, "test", List.of(first, second));
        var errors = new ArrayList<String>();
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", first, batch, errors);
        var secondContext = new ImportValidationContext<>(2, false, "test", batch.dataList(), batch);
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", second, secondContext, errors);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("班次编码重复"));
    }

    /**
     * 预加载已有编码后，即使请求页面看不到对应记录仍会拒绝导入。
     */
    @Test
    void rejectsCodeAlreadyInDatabase() {
        var business = mock(IShiftRuleService.class);
        var existing = new ShiftRule();
        existing.setId(11L);
        existing.setShiftCode("DAY");
        when(business.list(any(Wrapper.class))).thenReturn(List.of(existing));
        var service = new ShiftRuleExcelService(business, Mappers.getMapper(ShiftRuleConvert.class));
        var item = new ShiftRule();
        item.setShiftCode("day");
        var context = new ImportValidationContext<>(1, false, "test", List.of(item));
        service.prepareValidation(context);
        var errors = new ArrayList<String>();
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", item, context, errors);
        assertEquals(List.of("班次编码已存在"), errors);
    }
    /**
     * 反向日期仅报错一次；同日、正向日期和默认规则的空日期均可导入。
     */
    @Test
    void validatesImportDateBoundaries() {
        var service = new ShiftRuleExcelService(mock(IShiftRuleService.class),
                Mappers.getMapper(ShiftRuleConvert.class));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var item = new ShiftRule();
            item.setShiftCode("DAY");
            item.setShiftName("白班");
            item.setShiftHoursPerDay(BigDecimal.valueOf(8));
            var context = new ImportValidationContext<>(1, false, "test", List.of(item));
            var errors = new ArrayList<String>();
            item.setStartDate(LocalDate.of(2026, 11, 11));
            item.setEndDate(LocalDate.of(2026, 11, 10));
            service.validateFieldLegal(item, context, errors);
            assertEquals(List.of("截止日期不能早于起始日期"), errors);
            item.setEndDate(item.getStartDate());
            errors.clear();
            service.validateFieldLegal(item, context, errors);
            assertTrue(errors.isEmpty());
            item.setEndDate(item.getStartDate().plusDays(1));
            service.validateFieldLegal(item, context, errors);
            assertTrue(errors.isEmpty());
            item.setStartDate(null);
            service.validateFieldLegal(item, context, errors);
            assertTrue(errors.isEmpty());
            item.setStartDate(item.getEndDate());
            item.setEndDate(null);
            service.validateFieldLegal(item, context, errors);
            assertTrue(errors.isEmpty());
            item.setStartDate(null);
            service.validateFieldLegal(item, context, errors);
            assertTrue(errors.isEmpty());
        }
    }
}
