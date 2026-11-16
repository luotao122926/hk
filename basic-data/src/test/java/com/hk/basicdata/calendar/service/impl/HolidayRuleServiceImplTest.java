package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import com.hk.basicdata.calendar.convert.HolidayRuleConvert;
import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.domain.vo.HolidayRuleVO;
import com.hk.basicdata.calendar.mapper.HolidayRuleMapper;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.organization.domain.Organization;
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
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/**
 * 验证假日规则新增修改、组织快照及放假时间段规范化。
 *
 * @author hk
 * @date 2026-11-11 14:30:00
 */
class HolidayRuleServiceImplTest {
    /**
     * 新增修改前合并排序时间段、填充组织快照，重复规则编码被拒绝。
     */
    @Test
    void normalizesAndRejectsDuplicateCode() {
        var mapper = mock(HolidayRuleMapper.class);
        var organizations = mock(OrganizationMapper.class);
        var source = new Organization();
        source.setId(11L);
        source.setOrgCode("R01");
        source.setOrgName("组织一");
        when(organizations.selectOne(any())).thenReturn(source);
        var service = spy(new HolidayRuleServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "relatedMapper", organizations);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(HolidayRuleConvert.class));
        var dto = new HolidayRuleDTO();
        dto.setRuleCode("E01");
        dto.setRuleName("组织放假");
        dto.setOrgId(11L);
        dto.setOrgCode("R01");
        dto.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        dto.setSpecificDate(LocalDate.of(2026,11,11));
        dto.setEffectiveFrom(LocalDate.of(2026,11,11));
        dto.setEffectiveTo(LocalDate.of(2026,11,11));
        dto.setTimeRanges("11:00:00-13:00:00,10:00:00-12:00:00");
        doAnswer(call -> {
            HolidayRule item = call.getArgument(0);
            assertEquals("10:00:00-13:00:00", item.getTimeRanges());
            assertEquals("组织一", item.getOrgName());
            return true;
        }).when(service).save(any(HolidayRule.class));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            assertTrue(service.insertHolidayRule(dto));
            dto.setId(22L);
            var original = new HolidayRule();
            original.setId(22L);
            original.setStatus("0");
            doReturn(original).when(service).getById(22L);
            when(mapper.batchUpdate(anyList())).thenReturn(1);
            assertTrue(service.updateHolidayRule(dto));
            verify(mapper).batchUpdate(argThat(items -> {
                HolidayRule item = items.iterator().next();
                return "10:00:00-13:00:00".equals(item.getTimeRanges()) && "组织一".equals(item.getOrgName());
            }));
            var duplicate = new HolidayRuleVO();
            duplicate.setId(99L);
            when(mapper.selectByRuleCode(any())).thenReturn(duplicate);
            assertThrows(ServiceException.class, () -> service.insertHolidayRule(dto));
        }
    }

    /**
     * 新增和修改均在写库前拒绝空时间段、非法端点及不合理的起止顺序。
     *
     * @param ranges 不合法的放假时间段
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "9:00:00-12:00:00", "10:00:00-24:00:00", "10:00:00-10:00:00",
            "12:00:00-10:00:00", "23:00:00-01:00:00", "10:00:00-12:00:00,11:00:00-12:60:00"})
    void rejectsInvalidTimeRangesBeforeInsertOrUpdate(String ranges) {
        var mapper = mock(HolidayRuleMapper.class);
        var organizations = mock(OrganizationMapper.class);
        var source = new Organization();
        source.setId(11L);
        source.setOrgCode("ORG01");
        source.setOrgName("生产组织一");
        when(organizations.selectOne(any())).thenReturn(source);
        var service = spy(new HolidayRuleServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "relatedMapper", organizations);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(HolidayRuleConvert.class));
        var dto = new HolidayRuleDTO();
        dto.setRuleCode("H01");
        dto.setRuleName("放假");
        dto.setOrgId(11L);
        dto.setOrgCode("ORG01");
        dto.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        dto.setSpecificDate(LocalDate.of(2026, 11, 11));
        dto.setEffectiveFrom(LocalDate.of(2026, 11, 11));
        dto.setEffectiveTo(LocalDate.of(2026, 11, 11));
        dto.setTimeRanges(ranges);
        var original = new HolidayRule();
        original.setStatus("0");
        doReturn(original).when(service).getById(22L);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var insertError = assertThrows(ServiceException.class, () -> service.insertHolidayRule(dto));
            dto.setId(22L);
            var updateError = assertThrows(ServiceException.class, () -> service.updateHolidayRule(dto));
            assertEquals(insertError.getMessage(), updateError.getMessage());
            assertTrue(insertError.getMessage().contains("时间段"), insertError.getMessage());
            verify(service, never()).save(any(HolidayRule.class));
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
        var mapper = mock(HolidayRuleMapper.class);
        var organizations = mock(OrganizationMapper.class);
        var source = new Organization();
        source.setId(11L);
        source.setOrgCode("ORG01");
        source.setOrgName("生产组织一");
        when(organizations.selectOne(any())).thenReturn(source);
        var service = spy(new HolidayRuleServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "relatedMapper", organizations);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(HolidayRuleConvert.class));
        var dto = new HolidayRuleDTO();
        dto.setRuleCode("H01");
        dto.setRuleName("放假");
        dto.setOrgId(11L);
        dto.setOrgCode("ORG01");
        dto.setRecurrenceType(ExceptionCalendarRecurrenceType.ONCE);
        dto.setSpecificDate(LocalDate.of(2026, 11, 11));
        dto.setEffectiveFrom(effectiveFrom);
        dto.setEffectiveTo(effectiveTo);
        dto.setTimeRanges("10:00:00-12:00:00");
        var original = new HolidayRule();
        original.setStatus("0");
        doReturn(original).when(service).getById(22L);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var insertError = assertThrows(ServiceException.class, () -> service.insertHolidayRule(dto));
            dto.setId(22L);
            var updateError = assertThrows(ServiceException.class, () -> service.updateHolidayRule(dto));
            assertEquals(expectedMessage, insertError.getMessage());
            assertEquals(expectedMessage, updateError.getMessage());
            verify(service, never()).save(any(HolidayRule.class));
            verify(mapper, never()).batchUpdate(anyList());
        }
    }
}
