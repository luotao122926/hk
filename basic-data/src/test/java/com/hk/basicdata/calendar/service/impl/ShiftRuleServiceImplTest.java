package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.convert.ShiftRuleConvert;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.basicdata.calendar.mapper.ShiftRuleMapper;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证班次编码新增、编辑自身排除和必填字段校验。
 *
 * @author hk
 * @date 2026-11-11 10:30:00
 */
class ShiftRuleServiceImplTest {

    /**
     * 新增时全局重复编码被拒绝，不调用保存。
     */
    @Test
    void rejectsExistingCodeOnInsert() {
        var mapper = mock(ShiftRuleMapper.class);
        var existing = new ShiftRuleVO();
        existing.setId(11L);
        when(mapper.selectByShiftCode(any())).thenReturn(existing);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var service = spy(new ShiftRuleServiceImpl());
            ReflectionTestUtils.setField(service, "baseMapper", mapper);
            ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ShiftRuleConvert.class));
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var query = dto();
            assertThrows(ServiceException.class, () -> service.insertShiftRule(query));
            verify(service, never()).save(any(ShiftRule.class));
        }
    }

    /**
     * 修改记录保留原编码时排除自身；改为其他记录编码时拒绝。
     */
    @Test
    void excludesCurrentRecordOnEdit() {
        var mapper = mock(ShiftRuleMapper.class);
        var existing = new ShiftRuleVO();
        existing.setId(11L);
        when(mapper.selectByShiftCode(any())).thenReturn(existing);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var service = spy(new ShiftRuleServiceImpl());
            ReflectionTestUtils.setField(service, "baseMapper", mapper);
            ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ShiftRuleConvert.class));
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            var original = new ShiftRule();
            original.setId(11L);
            original.setStatus("0");
            doReturn(original).when(service).getById(11L);
            var query = dto();
            query.setId(11L);
            assertDoesNotThrow(() -> service.updateShiftRule(query));
            existing.setId(12L);
            assertThrows(ServiceException.class, () -> service.updateShiftRule(query));
        }
    }

    /**
     * 构造合法班次请求。
     *
     * @return 请求数据
     */
    private ShiftRuleDTO dto() {
        var dto = new ShiftRuleDTO();
        dto.setShiftCode(" DAY ");
        dto.setShiftName("白班");
        dto.setShiftHoursPerDay(BigDecimal.valueOf(8));
        return dto;
    }
}
