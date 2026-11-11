package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.convert.ResourceCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ResourceCalendarInstanceVO;
import com.hk.basicdata.calendar.mapper.ResourceCalendarInstanceMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.domain.ResourcePool;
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
class ResourceCalendarInstanceUpsertTest {
    /**
     * 传入无关主键不能影响唯一键定位，更新目标主键采用数据库匹配值。
     *
     * @param edit 是否使用修改入口
     * @param exists 唯一键是否已有记录
     */
    @ParameterizedTest
    @CsvSource({"false,false", "false,true", "true,false", "true,true"})
    void savesByUniqueKey(boolean edit, boolean exists) {
        var mapper = mock(ResourceCalendarInstanceMapper.class);
        var service = spy(new ResourceCalendarInstanceServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ResourceCalendarInstanceConvert.class));
        var pools = mock(ResourcePoolMapper.class);
        var pool = new ResourcePool();
        pool.setPoolCode("POOL01");
        when(pools.selectById(11L)).thenReturn(pool);
        ReflectionTestUtils.setField(service, "poolMapper", pools);
        var dto = new ResourceCalendarInstanceDTO();
        dto.setId(999L);
        dto.setCalDate(LocalDate.of(2026,11,11));
        dto.setGeneratedAt("15:00:00-16:00:00,11:00:00-13:00:00,10:00:00-12:00:00");
        dto.setObjectType("RESOURCE_POOL");
        dto.setObjectId(11L);
        dto.setObjectCode("POOL01");
        dto.setEffectiveAvailableHours(new java.math.BigDecimal("3.000000"));
        if (exists) {
            var matched = new ResourceCalendarInstanceVO();
            matched.setId(42L);
            when(mapper.selectByCalendarKey(any())).thenReturn(matched);
            var original = new ResourceCalendarInstance();
            original.setId(42L);
            original.setStatus("1");
            doReturn(original).when(service).getById(42L);
        }
        doAnswer(call -> {
            ResourceCalendarInstance entity = call.getArgument(0);
            assertEquals("10:00:00-13:00:00,15:00:00-16:00:00", entity.getGeneratedAt());
            assertEquals(new java.math.BigDecimal("4.000000"), entity.getEffectiveAvailableHours());
            assertNull(entity.getId());
            assertEquals("0", entity.getStatus());
            return true;
        }).when(service).save(any(ResourceCalendarInstance.class));
        when(mapper.batchUpdate(any(List.class))).thenAnswer(call -> {
            List<ResourceCalendarInstance> rows = call.getArgument(0);
            assertEquals("10:00:00-13:00:00,15:00:00-16:00:00", rows.get(0).getGeneratedAt());
            assertEquals(new java.math.BigDecimal("4.000000"), rows.get(0).getEffectiveAvailableHours());
            assertEquals(42L, rows.get(0).getId());
            assertEquals("1", rows.get(0).getStatus());
            return 1;
        });
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            assertTrue(edit ? service.updateResourceCalendarInstance(dto) : service.insertResourceCalendarInstance(dto));
        }
        verify(service, times(exists ? 0 : 1)).save(any(ResourceCalendarInstance.class));
        verify(mapper, times(exists ? 1 : 0)).batchUpdate(any(List.class));
        verify(service, never()).getById(999L);
    }
}
