package com.hk.basicdata.calendar.service.excel;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import com.hk.basicdata.calendar.convert.ExceptionCalendarConvert;
import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.calendar.mapper.ExceptionCalendarMapper;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.calendar.service.IExceptionCalendarService;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证异常日历导入的关联解析、条件校验与时间段规范化。
 *
 * @author hk
 * @date 2026-11-11 14:30:00
 */
class ExceptionCalendarExcelServiceTest {
    /**
     * 资源池关联按编码解析并填充快照，非法日期模式在导入时被拒绝。
     */
    @Test
    void resolvesSnapshotsAndValidatesRules() {
        var pools = mock(ResourcePoolMapper.class);
        var rule = new ResourcePool();
        rule.setId(11L);
        rule.setPoolCode("POOL01");
        rule.setPoolName("资源池一");
        when(pools.selectList(any())).thenReturn(List.of(rule));
        var service = new ExceptionCalendarExcelService(mock(IExceptionCalendarService.class),
                Mappers.getMapper(ExceptionCalendarConvert.class), pools,
                mock(ResourceMapper.class), mock(ExceptionCalendarMapper.class));
        var row = new ExceptionCalendar();
        row.setRuleCode("E01");
        row.setRuleName("例行检修");
        row.setObjectType("RESOURCE_POOL");
        row.setObjectCode("pool01");
        row.setRecurrenceType(ExceptionCalendarRecurrenceType.WEEKLY);
        row.setWeekDay(3);
        row.setEffectiveFrom(LocalDate.of(2026,11,11));
        row.setEffectiveTo(LocalDate.of(2026,11,11));
        row.setTimeRanges("11:00:00-13:00:00,10:00:00-12:00:00");
        var context = new ImportValidationContext<ExceptionCalendar>(1, false, "test", List.of(row));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            service.prepareValidation(context);
            var errors = new ArrayList<String>();
            service.validateForeignKey(row, context, errors);
            service.validateFieldLegal(row, context, errors);
            assertTrue(errors.isEmpty(), errors.toString());
            assertEquals(11L, row.getObjectId());
            assertEquals("POOL01", row.getObjectCode());
            assertEquals("资源池一", row.getObjectName());
            assertEquals("10:00:00-13:00:00", row.getTimeRanges());
            assertEquals("e01", service.getBatchUniqueValue(row, context));
            row.setSpecificDate(LocalDate.of(2026,11,11));
            service.validateFieldLegal(row, context, errors);
            assertFalse(errors.isEmpty());
        }
    }

    /**
     * 导入将空时间段、非法时刻与不合理的起止顺序记入行错误，保留原始错误数据。
     *
     * @param ranges 不合法的异常时间段
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "9:00:00-12:00:00", "10:00:00-24:00:00", "10:00:00-10:00:00",
            "12:00:00-10:00:00", "23:00:00-01:00:00", "10:00:00-12:00:00,11:00:00-12:60:00"})
    void collectsInvalidTimeRangeErrors(String ranges) {
        var business = mock(IExceptionCalendarService.class);
        var service = new ExceptionCalendarExcelService(business,
                Mappers.getMapper(ExceptionCalendarConvert.class), mock(ResourcePoolMapper.class),
                mock(ResourceMapper.class), mock(ExceptionCalendarMapper.class));
        var row = new ExceptionCalendar();
        row.setRuleCode("E01");
        row.setRuleName("检修");
        row.setObjectType("RESOURCE_POOL");
        row.setObjectId(11L);
        row.setObjectCode("POOL01");
        row.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        row.setSpecificDate(LocalDate.of(2026, 11, 11));
        row.setEffectiveFrom(LocalDate.of(2026, 11, 11));
        row.setEffectiveTo(LocalDate.of(2026, 11, 11));
        row.setTimeRanges(ranges);
        var context = new ImportValidationContext<ExceptionCalendar>(1, false, "test", List.of(row));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var errors = new ArrayList<String>();
            service.validateFieldLegal(row, context, errors);
            assertTrue(errors.stream().anyMatch(error -> error.contains("时间段")), errors.toString());
            if (ranges != null && !ranges.isBlank()) {
                assertEquals(ranges, row.getTimeRanges());
            }
            verifyNoInteractions(business);
        }
    }

    /**
     * 导入生效日期必填且顺序合理，指定日期必须在范围内，错误计入当前行。
     *
     * @param effectiveFrom 生效开始日期
     * @param effectiveTo 生效结束日期
     * @param expectedMessage 预期校验错误
     */
    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {
            "NULL,2026-11-11,生效开始日期不能为空",
            "2026-11-11,NULL,生效结束日期不能为空",
            "2026-11-11,2026-11-10,生效结束日期不能早于生效开始日期",
            "2026-11-12,2026-11-13,指定日期必须位于生效开始日期和生效结束日期之间"
    })
    void collectsInvalidEffectiveDateErrors(LocalDate effectiveFrom, LocalDate effectiveTo, String expectedMessage) {
        var business = mock(IExceptionCalendarService.class);
        var service = new ExceptionCalendarExcelService(business,
                Mappers.getMapper(ExceptionCalendarConvert.class), mock(ResourcePoolMapper.class),
                mock(ResourceMapper.class), mock(ExceptionCalendarMapper.class));
        var row = new ExceptionCalendar();
        row.setRuleCode("E01");
        row.setRuleName("检修");
        row.setObjectType("RESOURCE_POOL");
        row.setObjectId(11L);
        row.setObjectCode("POOL01");
        row.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        row.setSpecificDate(LocalDate.of(2026, 11, 11));
        row.setEffectiveFrom(effectiveFrom);
        row.setEffectiveTo(effectiveTo);
        row.setTimeRanges("10:00:00-12:00:00");
        var context = new ImportValidationContext<ExceptionCalendar>(1, false, "test", List.of(row));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var errors = new ArrayList<String>();
            service.validateFieldLegal(row, context, errors);
            assertTrue(errors.stream().anyMatch(error -> error.contains(expectedMessage)), errors.toString());
            verifyNoInteractions(business);
        }
    }
}
