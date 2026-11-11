package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import com.hk.basicdata.calendar.convert.ExceptionCalendarConvert;
import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.vo.ExceptionCalendarVO;
import com.hk.basicdata.calendar.mapper.ExceptionCalendarMapper;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证异常规则保存校验与当天异常区间合并。
 *
 * @author hk
 * @date 2026-11-11 14:30:00
 */
class ExceptionCalendarServiceImplTest {
    /**
     * 保存前去重排序时间段、验证对象关联，重复规则编码被拒绝。
     */
    @Test
    void normalizesAndRejectsDuplicateCode() {
        var mapper = mock(ExceptionCalendarMapper.class);
        var resources = mock(ResourceMapper.class);
        var source = new com.hk.basicdata.resource.domain.Resource();
        source.setResourceCode("R01");
        source.setResourceName("设备一");
        when(resources.selectById(11L)).thenReturn(source);
        var service = spy(new ExceptionCalendarServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "relatedMapper", resources);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ExceptionCalendarConvert.class));
        var dto = new ExceptionCalendarDTO();
        dto.setRuleCode("E01");
        dto.setRuleName("检修");
        dto.setObjectType("RESOURCE");
        dto.setObjectId(11L);
        dto.setObjectCode("R01");
        dto.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        dto.setSpecificDate(LocalDate.of(2026,11,11));
        dto.setEffectiveFrom(LocalDate.of(2026,11,11));
        dto.setEffectiveTo(LocalDate.of(2026,11,11));
        dto.setTimeRanges("11:00:00-13:00:00,10:00:00-12:00:00");
        doAnswer(call -> {
            ExceptionCalendar item = call.getArgument(0);
            assertEquals("10:00:00-13:00:00", item.getTimeRanges());
            assertEquals("设备一", item.getObjectName());
            return true;
        }).when(service).save(any(ExceptionCalendar.class));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            assertTrue(service.insertExceptionCalendar(dto));
            dto.setId(22L);
            var original = new ExceptionCalendar();
            original.setId(22L);
            original.setStatus("0");
            doReturn(original).when(service).getById(22L);
            when(mapper.batchUpdate(anyList())).thenReturn(1);
            assertTrue(service.updateExceptionCalendar(dto));
            verify(mapper).batchUpdate(argThat(items ->
                    "10:00:00-13:00:00".equals(items.iterator().next().getTimeRanges())));
            var duplicate = new ExceptionCalendarVO();
            duplicate.setId(99L);
            when(mapper.selectByRuleCode(any())).thenReturn(duplicate);
            assertThrows(ServiceException.class, () -> service.insertExceptionCalendar(dto));
        }
    }

    /**
     * 新增和修改均在写库前拒绝空时间段、非法端点及不合理的起止顺序。
     *
     * @param ranges 不合法的异常时间段
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "9:00:00-12:00:00", "10:00:00-24:00:00", "10:00:00-10:00:00",
            "12:00:00-10:00:00", "23:00:00-01:00:00", "10:00:00-12:00:00,11:00:00-12:60:00"})
    void rejectsInvalidTimeRangesBeforeInsertOrUpdate(String ranges) {
        var mapper = mock(ExceptionCalendarMapper.class);
        var service = spy(new ExceptionCalendarServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ExceptionCalendarConvert.class));
        var dto = new ExceptionCalendarDTO();
        dto.setRuleCode("E01");
        dto.setRuleName("检修");
        dto.setObjectType("RESOURCE");
        dto.setObjectId(11L);
        dto.setObjectCode("R01");
        dto.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        dto.setSpecificDate(LocalDate.of(2026, 11, 11));
        dto.setEffectiveFrom(LocalDate.of(2026, 11, 11));
        dto.setEffectiveTo(LocalDate.of(2026, 11, 11));
        dto.setTimeRanges(ranges);
        var original = new ExceptionCalendar();
        original.setStatus("0");
        doReturn(original).when(service).getById(22L);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var insertError = assertThrows(ServiceException.class, () -> service.insertExceptionCalendar(dto));
            dto.setId(22L);
            var updateError = assertThrows(ServiceException.class, () -> service.updateExceptionCalendar(dto));
            assertEquals(insertError.getMessage(), updateError.getMessage());
            assertTrue(insertError.getMessage().contains("时间段"), insertError.getMessage());
            verify(service, never()).save(any(ExceptionCalendar.class));
            verify(mapper, never()).batchUpdate(anyList());
        }
    }

    /**
     * 新增和修改均拒绝缺失、倒序及不覆盖指定日期的生效范围，且不写入数据库。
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
    void rejectsInvalidEffectiveDatesBeforeInsertOrUpdate(LocalDate effectiveFrom, LocalDate effectiveTo,
                                                         String expectedMessage) {
        var mapper = mock(ExceptionCalendarMapper.class);
        var service = spy(new ExceptionCalendarServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ExceptionCalendarConvert.class));
        var dto = new ExceptionCalendarDTO();
        dto.setRuleCode("E01");
        dto.setRuleName("检修");
        dto.setObjectType("RESOURCE");
        dto.setObjectId(11L);
        dto.setObjectCode("R01");
        dto.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        dto.setSpecificDate(LocalDate.of(2026, 11, 11));
        dto.setEffectiveFrom(effectiveFrom);
        dto.setEffectiveTo(effectiveTo);
        dto.setTimeRanges("10:00:00-12:00:00");
        var original = new ExceptionCalendar();
        original.setStatus("0");
        doReturn(original).when(service).getById(22L);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var insertError = assertThrows(ServiceException.class, () -> service.insertExceptionCalendar(dto));
            dto.setId(22L);
            var updateError = assertThrows(ServiceException.class, () -> service.updateExceptionCalendar(dto));
            assertEquals(expectedMessage, insertError.getMessage());
            assertEquals(expectedMessage, updateError.getMessage());
            verify(service, never()).save(any(ExceptionCalendar.class));
            verify(mapper, never()).batchUpdate(anyList());
        }
    }
}
