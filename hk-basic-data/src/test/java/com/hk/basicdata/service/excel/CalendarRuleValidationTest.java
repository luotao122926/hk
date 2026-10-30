package com.hk.basicdata.service.excel;

import com.hk.basicdata.convert.ExceptionCalendarConvert;
import com.hk.basicdata.convert.HolidayRuleConvert;
import com.hk.basicdata.convert.ShiftRuleConvert;
import com.hk.basicdata.domain.ExceptionCalendar;
import com.hk.basicdata.domain.HolidayRule;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.ShiftRule;
import com.hk.basicdata.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.mapper.ResourceMapper;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.service.IExceptionCalendarService;
import com.hk.basicdata.service.IHolidayRuleService;
import com.hk.basicdata.service.IShiftRuleService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 班次、假日、异常日历的字段边界和新增导入校验测试。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
class CalendarRuleValidationTest {

    /**
     * 验证默认班次允许空日期，日期顺序、正工时和四位小数受到约束。
     */
    @Test
    void validatesShiftRuleBoundaries() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            ShiftRuleDTO dto = new ShiftRuleDTO();
            dto.setPoolCode("POOL");
            dto.setShiftHoursPerDay(new BigDecimal("0.0001"));
            assertTrue(validator.validate(dto).isEmpty());
            dto.setShiftHoursPerDay(BigDecimal.ZERO);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setShiftHoursPerDay(new BigDecimal("1.12345"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setShiftHoursPerDay(new BigDecimal("99999.9999"));
            assertTrue(validator.validate(dto).isEmpty());
            dto.setShiftHoursPerDay(new BigDecimal("100000"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setShiftHoursPerDay(new BigDecimal("8"));
            dto.setStartDate(LocalDate.of(2026, 10, 30));
            dto.setEndDate(LocalDate.of(2026, 10, 29));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setEndDate(dto.getStartDate());
            assertTrue(validator.validate(dto).isEmpty());
            dto.setStatus("INVALID");
            assertFalse(validator.validate(dto).isEmpty());
        }
    }

    /**
     * 验证假日是否枚举、来源枚举及非负维护时长。
     */
    @Test
    void validatesHolidayAndExceptionEnums() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            HolidayRuleDTO holiday = new HolidayRuleDTO();
            holiday.setOrgCode("ORG");
            holiday.setIsHolidayFlag("Y");
            assertTrue(validator.validate(holiday).isEmpty());
            holiday.setIsHolidayFlag("N");
            assertTrue(validator.validate(holiday).isEmpty());
            holiday.setIsHolidayFlag("INVALID");
            assertFalse(validator.validate(holiday).isEmpty());
            holiday.setIsHolidayFlag("Y");
            holiday.setHolidayRule("x".repeat(101));
            assertFalse(validator.validate(holiday).isEmpty());

            ExceptionCalendarDTO exception = new ExceptionCalendarDTO();
            exception.setResourceCode("DEVICE");
            exception.setMaintenanceHours(BigDecimal.ZERO);
            exception.setSourceType("ENTERPRISE_IMPORT");
            assertTrue(validator.validate(exception).isEmpty());
            exception.setSourceType("STANDARD_MAINTENANCE");
            assertTrue(validator.validate(exception).isEmpty());
            exception.setSourceType("OTHER");
            assertFalse(validator.validate(exception).isEmpty());
            exception.setSourceType("STANDARD_MAINTENANCE");
            exception.setMaintenanceHours(new BigDecimal("-0.0001"));
            assertFalse(validator.validate(exception).isEmpty());
            exception.setMaintenanceHours(new BigDecimal("1.12345"));
            assertFalse(validator.validate(exception).isEmpty());
        }
    }

    /**
     * 验证班次批量关联缓存、同内容允许新增、批次隔离及禁止更新导入。
     */
    @Test
    void preloadsShiftReferencesWithoutPerRowQueries() {
        ResourcePoolMapper mapper = mock(ResourcePoolMapper.class);
        IShiftRuleService persistence = mock(IShiftRuleService.class);
        ResourcePool pool = new ResourcePool();
        pool.setId(10L);
        pool.setPoolCode("POOL");
        pool.setPoolName("装配池");
        when(mapper.selectList(any())).thenReturn(List.of(pool));
        ShiftRuleExcelService service = new ShiftRuleExcelService(persistence, Mappers.getMapper(ShiftRuleConvert.class));
        ReflectionTestUtils.setField(service, "relatedMapper", mapper);
        ShiftRule first = new ShiftRule();
        first.setPoolCode("pool");
        ShiftRule second = new ShiftRule();
        second.setPoolCode("pool");
        var batch = new ImportValidationContext<>(0, false, "admin", List.of(first, second));
        service.prepareValidation(batch);
        List<String> errors = new ArrayList<>();
        for (ShiftRule row : batch.dataList()) {
            var context = new ImportValidationContext<>(2, false, "admin", batch.dataList(), batch);
            service.validateForeignKey(row, context, errors);
            ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
            assertEquals(10L, row.getPoolId());
            assertEquals("POOL", row.getPoolCode());
            assertEquals("装配池", row.getPoolName());
            assertNull(row.getId());
        }
        assertTrue(errors.isEmpty());
        var isolated = new ImportValidationContext<>(0, false, "admin", List.of(first));
        service.validateForeignKey(first, isolated, errors);
        assertEquals(List.of("资源池编码不存在"), errors);
        assertThrows(ServiceException.class, () -> service.prepareValidation(
                new ImportValidationContext<>(0, true, "admin", List.of(first))));
        verify(mapper).selectList(any());
        verifyNoMoreInteractions(mapper, persistence);
    }

    /**
     * 验证组织关联快照、缺失关联错误及禁止更新导入。
     */
    @Test
    void preloadsHolidayOrganizationReferences() {
        OrganizationMapper mapper = mock(OrganizationMapper.class);
        IHolidayRuleService persistence = mock(IHolidayRuleService.class);
        Organization org = new Organization();
        org.setId(20L);
        org.setOrgCode("ORG");
        org.setOrgName("生产组织");
        when(mapper.selectList(any())).thenReturn(List.of(org));
        HolidayRuleExcelService service = new HolidayRuleExcelService(persistence, Mappers.getMapper(HolidayRuleConvert.class));
        ReflectionTestUtils.setField(service, "relatedMapper", mapper);
        HolidayRule row = new HolidayRule();
        row.setOrgCode("org");
        var context = new ImportValidationContext<>(0, false, "admin", List.of(row));
        service.prepareValidation(context);
        List<String> errors = new ArrayList<>();
        service.validateForeignKey(row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(20L, row.getOrgId());
        assertEquals("ORG", row.getOrgCode());
        assertEquals("生产组织", row.getOrgName());
        row.setOrgCode("MISSING");
        service.validateForeignKey(row, context, errors);
        assertEquals(List.of("组织编码不存在"), errors);
        assertThrows(ServiceException.class, () -> service.prepareValidation(
                new ImportValidationContext<>(0, true, "admin", List.of(row))));
        verify(mapper).selectList(any());
        verifyNoMoreInteractions(mapper, persistence);
    }

    /**
     * 验证资源关联快照、缺失关联错误及禁止更新导入。
     */
    @Test
    void preloadsExceptionResourceReferences() {
        ResourceMapper mapper = mock(ResourceMapper.class);
        IExceptionCalendarService persistence = mock(IExceptionCalendarService.class);
        Resource resource = new Resource();
        resource.setId(30L);
        resource.setResourceCode("DEVICE");
        resource.setResourceName("设备");
        when(mapper.selectList(any())).thenReturn(List.of(resource));
        ExceptionCalendarExcelService service = new ExceptionCalendarExcelService(
                persistence, Mappers.getMapper(ExceptionCalendarConvert.class));
        ReflectionTestUtils.setField(service, "relatedMapper", mapper);
        ExceptionCalendar row = new ExceptionCalendar();
        row.setResourceCode("device");
        var context = new ImportValidationContext<>(0, false, "admin", List.of(row));
        service.prepareValidation(context);
        List<String> errors = new ArrayList<>();
        service.validateForeignKey(row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(30L, row.getResourceId());
        assertEquals("DEVICE", row.getResourceCode());
        assertEquals("设备", row.getResourceName());
        row.setResourceCode("MISSING");
        service.validateForeignKey(row, context, errors);
        assertEquals(List.of("资源编码不存在"), errors);
        assertThrows(ServiceException.class, () -> service.prepareValidation(
                new ImportValidationContext<>(0, true, "admin", List.of(row))));
        verify(mapper).selectList(any());
        verifyNoMoreInteractions(mapper, persistence);
    }
}
