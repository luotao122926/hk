package com.hk.basicdata.calendar.service.excel;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import com.hk.basicdata.calendar.convert.HolidayRuleConvert;
import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.mapper.HolidayRuleMapper;
import com.hk.basicdata.calendar.service.IHolidayRuleService;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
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
 * 验证假日规则导入的组织快照、重复编码及日期校验。
 *
 * @author hk
 * @date 2026-11-11 15:35:00
 */
class HolidayRuleExcelServiceTest {

    /**
     * 导入按组织编码解析快照，合并时间段并拒绝数据库重复编码。
     */
    @Test
    void resolvesOrganizationAndValidatesImport() {
        var organizations = mock(OrganizationMapper.class);
        var mapper = mock(HolidayRuleMapper.class);
        var source = new Organization();
        source.setId(11L);
        source.setOrgCode("ORG01");
        source.setOrgName("生产组织一");
        when(organizations.selectList(any())).thenReturn(List.of(source));
        var existing = new HolidayRule();
        existing.setId(99L);
        existing.setRuleCode("H01");
        when(mapper.selectList(any())).thenReturn(List.of(existing));
        var service = new HolidayRuleExcelService(mock(IHolidayRuleService.class), Mappers.getMapper(HolidayRuleConvert.class));
        ReflectionTestUtils.setField(service, "relatedMapper", organizations);
        ReflectionTestUtils.setField(service, "mapper", mapper);
        var row = new HolidayRule();
        row.setRuleCode("h01");
        row.setRuleName("周三放假");
        row.setOrgCode("org01");
        row.setRecurrenceType(ExceptionCalendarRecurrenceType.WEEKLY);
        row.setWeekDay(3);
        row.setEffectiveFrom(LocalDate.of(2026, 11, 11));
        row.setEffectiveTo(LocalDate.of(2026, 11, 11));
        row.setTimeRanges("11:00:00-13:00:00,10:00:00-12:00:00");
        var context = new ImportValidationContext<HolidayRule>(1, false, "test", List.of(row));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            service.prepareValidation(context);
            var errors = new ArrayList<String>();
            service.validateForeignKey(row, context, errors);
            service.validateFieldLegal(row, context, errors);
            assertTrue(errors.isEmpty(), errors.toString());
            assertEquals(11L, row.getOrgId());
            assertEquals("ORG01", row.getOrgCode());
            assertEquals("生产组织一", row.getOrgName());
            assertEquals("10:00:00-13:00:00", row.getTimeRanges());
            assertEquals("99", context.getCache(ImportValidationContext.EXISTING, String.class).get("h01"));
            assertEquals("h01", service.getBatchUniqueValue(row, context));
            row.setSpecificDate(LocalDate.of(2026, 11, 11));
            service.validateFieldLegal(row, context, errors);
            assertFalse(errors.isEmpty());
            assertEquals(HolidayRuleDTO.class, service.getQueryClass());
        }
    }

    /**
     * 导入将空时间段、非法时刻与不合理的起止顺序记入行错误，保留原始错误数据。
     *
     * @param ranges 不合法的放假时间段
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "9:00:00-12:00:00", "10:00:00-24:00:00", "10:00:00-10:00:00",
            "12:00:00-10:00:00", "23:00:00-01:00:00", "10:00:00-12:00:00,11:00:00-12:60:00"})
    void collectsInvalidTimeRangeErrors(String ranges) {
        var business = mock(IHolidayRuleService.class);
        var service = new HolidayRuleExcelService(business, Mappers.getMapper(HolidayRuleConvert.class));
        var row = new HolidayRule();
        row.setRuleCode("H01");
        row.setRuleName("放假");
        row.setOrgId(11L);
        row.setOrgCode("ORG01");
        row.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        row.setSpecificDate(LocalDate.of(2026, 11, 11));
        row.setEffectiveFrom(LocalDate.of(2026, 11, 11));
        row.setEffectiveTo(LocalDate.of(2026, 11, 11));
        row.setTimeRanges(ranges);
        var context = new ImportValidationContext<HolidayRule>(1, false, "test", List.of(row));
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
        var business = mock(IHolidayRuleService.class);
        var service = new HolidayRuleExcelService(business, Mappers.getMapper(HolidayRuleConvert.class));
        var row = new HolidayRule();
        row.setRuleCode("H01");
        row.setRuleName("放假");
        row.setOrgId(11L);
        row.setOrgCode("ORG01");
        row.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        row.setSpecificDate(LocalDate.of(2026, 11, 11));
        row.setEffectiveFrom(effectiveFrom);
        row.setEffectiveTo(effectiveTo);
        row.setTimeRanges("10:00:00-12:00:00");
        var context = new ImportValidationContext<HolidayRule>(1, false, "test", List.of(row));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var errors = new ArrayList<String>();
            service.validateFieldLegal(row, context, errors);
            assertTrue(errors.stream().anyMatch(error -> error.contains(expectedMessage)), errors.toString());
            verifyNoInteractions(business);
        }
    }
}
