package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.convert.ShiftGroupCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.mapper.ShiftGroupCalendarInstanceMapper;
import com.hk.basicdata.calendar.mapper.ShiftRuleMapper;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证时间段小时计算、非法区间拒绝和新增修改覆盖外部小时数。
 *
 * @author hk
 * @date 2026-11-11 10:40:00
 */
class ShiftGroupCalendarInstanceServiceImplTest {

    /**
     * 示例分钟、单秒、空值和不连续区间均按秒累加后统一换算。
     */
    @Test
    void calculatesHoursFromSeconds() {
        var service = new ShiftGroupCalendarInstanceServiceImpl();
        assertEquals(new BigDecimal("0.033333"), service.calculateEffectiveAvailableHours(
                "10:40:00-10:41:00,10:42:00-10:43:00"));
        assertEquals(new BigDecimal("0.000278"), service.calculateEffectiveAvailableHours("10:40:00-10:40:01"));
        assertEquals(new BigDecimal("8.000000"), service.calculateEffectiveAvailableHours(
                "13:00:00-17:00:00, 08:00:00-12:00:00"));
        assertEquals(new BigDecimal("2.000000"), service.calculateEffectiveAvailableHours(
                "08:00:00-09:00:00,09:00:00-10:00:00"));
        assertEquals(0, BigDecimal.ZERO.compareTo(service.calculateEffectiveAvailableHours(null)));
        assertEquals(0, BigDecimal.ZERO.compareTo(service.calculateEffectiveAvailableHours("  ")));
    }

    /**
     * 乱序交叉、包含、重复以及连续重叠区间按并集计算，不重复计时。
     */
    @Test
    void mergesOverlappingRanges() {
        var service = new ShiftGroupCalendarInstanceServiceImpl();
        assertEquals(new BigDecimal("3.000000"), service.calculateEffectiveAvailableHours(
                "11:00:00-13:00:00,10:00:00-12:00:00"));
        assertEquals(new BigDecimal("2.000000"), service.calculateEffectiveAvailableHours(
                "10:00:00-12:00:00,10:30:00-11:00:00,10:00:00-12:00:00"));
        assertEquals(new BigDecimal("5.000000"), service.calculateEffectiveAvailableHours(
                "13:00:00-14:00:00,09:00:00-11:00:00,08:00:00-10:00:00,10:30:00-12:00:00"));
    }

    /**
     * 合并结果按开始时间排序并规范化秒格式，重复处理保持结果一致。
     */
    @Test
    void normalizesGeneratedAtInTimeOrder() {
        var service = new ShiftGroupCalendarInstanceServiceImpl();
        var item = new ShiftGroupCalendarInstance();
        item.setGeneratedAt(" 15:00:00-16:00:00,11:00:00-13:00:00,10:00:00-12:00:00,10:30:00-11:00:00,16:00:00-17:00:00 ");
        service.normalizeAvailableTime(item);
        assertEquals("10:00:00-13:00:00,15:00:00-17:00:00", item.getGeneratedAt());
        assertEquals(new BigDecimal("5.000000"), item.getEffectiveAvailableHours());
        service.normalizeAvailableTime(item);
        assertEquals("10:00:00-13:00:00,15:00:00-17:00:00", item.getGeneratedAt());
        assertEquals(new BigDecimal("5.000000"), item.getEffectiveAvailableHours());
    }

    /**
     * 非法格式、空段、无效时钟和倒序均不能静默写入。
     */
    @Test
    void rejectsInvalidRanges() {
        var service = new ShiftGroupCalendarInstanceServiceImpl();
        for (String value : List.of("10:40-10:41", "24:00:00-25:00:00", "10:40:00-10:40:00",
                "23:00:00-01:00:00", "10:40:00-10:41:00,")) {
            assertThrows(ServiceException.class, () -> service.calculateEffectiveAvailableHours(value), value);
        }
    }

    /**
     * 新增修改使用实际转换器与校验器，持久化数值始终由时间段重新计算。
     */
    @Test
    void overridesClientHoursOnInsertAndUpdate() {
        var mapper = mock(ShiftGroupCalendarInstanceMapper.class);
        var rules = mock(ShiftRuleMapper.class);
        when(rules.selectById(11L)).thenReturn(new ShiftRule());
        var service = spy(new ShiftGroupCalendarInstanceServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "shiftRuleMapper", rules);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ShiftGroupCalendarInstanceConvert.class));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            doAnswer(call -> {
                ShiftGroupCalendarInstance entity = call.getArgument(0);
                assertEquals(new BigDecimal("0.033333"), entity.getEffectiveAvailableHours());
                return true;
            }).when(service).save(any(ShiftGroupCalendarInstance.class));
            var dto = new ShiftGroupCalendarInstanceDTO();
            dto.setShiftRuleId(11L);
            dto.setCalDate(LocalDate.of(2026, 11, 11));
            dto.setEffectiveAvailableHours(BigDecimal.valueOf(999));
            dto.setGeneratedAt("10:40:00-10:41:00,10:42:00-10:43:00");
            assertTrue(service.insertShiftGroupCalendarInstance(dto));
            var original = new ShiftGroupCalendarInstance();
            original.setId(1L);
            original.setStatus("0");
            doReturn(original).when(service).getById(1L);
            doAnswer(call -> {
                List<ShiftGroupCalendarInstance> rows = call.getArgument(0);
                assertEquals(new BigDecimal("1.000000"), rows.get(0).getEffectiveAvailableHours());
                assertEquals("10:00:00-11:00:00", rows.get(0).getGeneratedAt());
                return 1;
            }).when(mapper).batchUpdate(any(List.class));
            var matched = new com.hk.basicdata.calendar.domain.vo.ShiftGroupCalendarInstanceVO();
            matched.setId(1L);
            when(mapper.selectByCalendarKey(any())).thenReturn(matched);
            dto.setId(1L);
            dto.setGeneratedAt("10:30:00-11:00:00,10:00:00-10:45:00");
            assertTrue(service.updateShiftGroupCalendarInstance(dto));
        }
    }
}
