package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.convert.ShiftGroupCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftGroupCalendarInstanceVO;
import com.hk.basicdata.calendar.mapper.ShiftGroupCalendarInstanceMapper;
import com.hk.basicdata.calendar.mapper.ShiftRuleMapper;
import com.hk.basicdata.calendar.domain.ShiftRule;
import jakarta.validation.Validation;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证新增和修改入口均按唯一键命中结果选择新增或更新。
 *
 * @author hk
 * @date 2026-11-11
 */
class ShiftGroupCalendarInstanceUpsertTest {
    /**
     * 传入无关主键不能影响唯一键定位，更新目标主键采用数据库匹配值。
     *
     * @param edit 是否使用修改入口
     * @param exists 唯一键是否已有记录
     */
    @ParameterizedTest
    @CsvSource({"false,false", "false,true", "true,false", "true,true"})
    void savesByUniqueKey(boolean edit, boolean exists) {
        var mapper = mock(ShiftGroupCalendarInstanceMapper.class);
        var service = spy(new ShiftGroupCalendarInstanceServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ShiftGroupCalendarInstanceConvert.class));
        var rules = mock(ShiftRuleMapper.class);
        when(rules.selectById(11L)).thenReturn(new ShiftRule());
        ReflectionTestUtils.setField(service, "shiftRuleMapper", rules);
        var dto = new ShiftGroupCalendarInstanceDTO();
        dto.setId(999L);
        dto.setCalDate(LocalDate.of(2026,11,11));
        dto.setShiftRuleId(11L);
        dto.setGeneratedAt("11:00:00-13:00:00,10:00:00-12:00:00");
        if (exists) {
            var matched = new ShiftGroupCalendarInstanceVO();
            matched.setId(42L);
            when(mapper.selectByCalendarKey(any())).thenReturn(matched);
            var original = new ShiftGroupCalendarInstance();
            original.setId(42L);
            original.setStatus("1");
            doReturn(original).when(service).getById(42L);
        }
        doAnswer(call -> {
            ShiftGroupCalendarInstance entity = call.getArgument(0);
            assertNull(entity.getId());
            assertEquals("0", entity.getStatus());
            return true;
        }).when(service).save(any(ShiftGroupCalendarInstance.class));
        when(mapper.batchUpdate(any(List.class))).thenAnswer(call -> {
            List<ShiftGroupCalendarInstance> rows = call.getArgument(0);
            assertEquals(42L, rows.get(0).getId());
            assertEquals("1", rows.get(0).getStatus());
            return 1;
        });
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            assertTrue(edit ? service.updateShiftGroupCalendarInstance(dto) : service.insertShiftGroupCalendarInstance(dto));
        }
        verify(service, times(exists ? 0 : 1)).save(any(ShiftGroupCalendarInstance.class));
        verify(mapper, times(exists ? 1 : 0)).batchUpdate(any(List.class));
        verify(service, never()).getById(999L);
    }
}
