package com.hk.basicdata.calendar;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证异常规则模式互斥、生效日期和数值边界。
 *
 * @author hk
 * @date 2026-11-11 12:30:00
 */
class ExceptionCalendarValidationTest {
    /**
     * 校验三种模式的必要条件与互斥字段，覆盖无效月日和生效边界。
     */
    @Test
    void validatesRecurrenceConditions() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var dto = new ExceptionCalendarDTO();
            dto.setRuleCode("E01");
            dto.setRuleName("测试");
            dto.setObjectType("RESOURCE");
            dto.setObjectId(1L);
            dto.setObjectCode("S01");
            dto.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
            dto.setSpecificDate(LocalDate.of(2026,11,11));
            dto.setEffectiveFrom(LocalDate.of(2026,11,11));
            dto.setEffectiveTo(LocalDate.of(2026,11,11));
            dto.setTimeRanges("10:00:00-12:00:00");
            assertTrue(validator.validate(dto).isEmpty());
            dto.setObjectType("RESOURCE_POOL");
            assertTrue(validator.validate(dto).isEmpty());
            dto.setObjectType("SHIFT_RULE");
            assertFalse(validator.validateProperty(dto, "objectType").isEmpty());
            dto.setObjectType("RESOURCE");
            dto.setWeekDay(3);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setSpecificDate(null);
            dto.setRecurrenceType(ExceptionCalendarRecurrenceType.WEEKLY);
            dto.setEffectiveFrom(null);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setEffectiveFrom(LocalDate.of(2026,11,11));
            assertTrue(validator.validate(dto).isEmpty());
            dto.setWeekDay(8);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setWeekDay(null);
            dto.setRecurrenceType(ExceptionCalendarRecurrenceType.MONTHLY);
            dto.setMonthDay(31);
            assertTrue(validator.validate(dto).isEmpty());
            dto.setMonthDay(32);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setMonthDay(31);
            dto.setEffectiveTo(LocalDate.of(2026,11,10));
            assertFalse(validator.validate(dto).isEmpty());
        }
    }

    /**
     * 所有日期模式强制填写生效起止日期，校验日期顺序并允许首尾同日。
     *
     * @param recurrence 日期模式编码
     */
    @ParameterizedTest
    @EnumSource(ExceptionCalendarRecurrenceType.class)
    void requiresEffectiveDatesForEveryRecurrence(ExceptionCalendarRecurrenceType recurrence) {
        var dto = new ExceptionCalendarDTO();
        dto.setRuleCode("E01");
        dto.setRuleName("检修");
        dto.setObjectType("RESOURCE");
        dto.setObjectId(1L);
        dto.setObjectCode("R01");
        dto.setRecurrenceType(recurrence);
        dto.setTimeRanges("10:00:00-12:00:00");
        var date = LocalDate.of(2026, 11, 11);
        if (recurrence == ExceptionCalendarRecurrenceType.ONCE) dto.setSpecificDate(date);
        if (recurrence == ExceptionCalendarRecurrenceType.WEEKLY) dto.setWeekDay(3);
        if (recurrence == ExceptionCalendarRecurrenceType.MONTHLY) dto.setMonthDay(11);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertTrue(validator.validate(dto).stream().anyMatch(error ->
                    "生效开始日期不能为空".equals(error.getMessage())));
            assertTrue(validator.validate(dto).stream().anyMatch(error ->
                    "生效结束日期不能为空".equals(error.getMessage())));
            dto.setEffectiveFrom(date);
            assertEquals(1, validator.validate(dto).size());
            dto.setEffectiveTo(date);
            assertTrue(validator.validate(dto).isEmpty());
            dto.setEffectiveFrom(null);
            assertEquals(1, validator.validate(dto).size());
            dto.setEffectiveFrom(date);
            dto.setEffectiveTo(date.minusDays(1));
            var errors = validator.validate(dto);
            assertEquals(1, errors.size());
            assertEquals("生效结束日期不能早于生效开始日期", errors.iterator().next().getMessage());
            dto.setEffectiveTo(date.plusDays(1));
            assertTrue(validator.validate(dto).isEmpty());
            if (recurrence == ExceptionCalendarRecurrenceType.ONCE) {
                dto.setSpecificDate(date.plusDays(1));
                assertTrue(validator.validate(dto).isEmpty());
                dto.setSpecificDate(date.minusDays(1));
                assertFalse(validator.validate(dto).isEmpty());
                dto.setSpecificDate(date.plusDays(2));
                assertFalse(validator.validate(dto).isEmpty());
            }
        }
    }
}
