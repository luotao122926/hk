package com.hk.basicdata.calendar.service.excel;

import com.hk.basicdata.calendar.convert.ShiftGroupCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.basicdata.calendar.service.IShiftGroupCalendarInstanceService;
import com.hk.basicdata.calendar.service.IShiftRuleService;
import com.hk.basicdata.calendar.mapper.ShiftGroupCalendarInstanceMapper;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.processor.ExcelFieldDefinition;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Set;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 验证规则描述导入解析、列权限与独立查询对象导出。
 *
 * @author hk
 * @date 2026-11-11 09:45:00
 */
class ShiftGroupCalendarInstanceExcelServiceTest {

    /**
     * 解析必填班次且不访问逐行数据库。
     */
    @Test
    void resolvesShiftByDescription() {
        var shifts = mock(IShiftRuleService.class);
        var rule = shift(11L);
        when(shifts.selectShiftRuleList(any(ShiftRuleDTO.class))).thenReturn(List.of(rule));
        var service = new ShiftGroupCalendarInstanceExcelService(mock(IShiftGroupCalendarInstanceService.class),
                Mappers.getMapper(ShiftGroupCalendarInstanceConvert.class), shifts, mock(ShiftGroupCalendarInstanceMapper.class));
        var row = new ShiftGroupCalendarInstance();
        row.setShiftRuleCode("DAY");
        var context = new ImportValidationContext<>(1, false, "test", List.of(row));
        assertDoesNotThrow(() -> service.prepareValidation(context));
        var errors = new ArrayList<String>();
        service.validateForeignKey(row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(11L, row.getShiftRuleId());
        assertEquals("DAY", row.getShiftRuleCode());
        assertEquals("白班", row.getShiftRuleName());
        verify(shifts, times(1)).selectShiftRuleList(any(ShiftRuleDTO.class));
    }

    /**
     * 不存在的班次编码拒绝导入，不能任意选择技术标识。
     */
    @Test
    void rejectsUnknownRuleCode() {
        var shifts = mock(IShiftRuleService.class);
        when(shifts.selectShiftRuleList(any(ShiftRuleDTO.class))).thenReturn(List.of(shift(11L)));
        var service = new ShiftGroupCalendarInstanceExcelService(mock(IShiftGroupCalendarInstanceService.class),
                Mappers.getMapper(ShiftGroupCalendarInstanceConvert.class), shifts, mock(ShiftGroupCalendarInstanceMapper.class));
        var row = new ShiftGroupCalendarInstance();
        row.setShiftRuleCode("MISSING");
        var context = new ImportValidationContext<>(1, false, "test", List.of(row));
        service.prepareValidation(context);
        var errors = new ArrayList<String>();
        service.validateForeignKey(row, context, errors);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("编码不存在"));
    }

    /**
     * 导出直接传递查询对象，日期范围和可用时间文本不丢失或转换。
     */
    @Test
    void exportsUsingUnmodifiedQueryDto() {
        var business = mock(IShiftGroupCalendarInstanceService.class);
        when(business.selectShiftGroupCalendarInstanceList(any())).thenReturn(List.of());
        var service = new ShiftGroupCalendarInstanceExcelService(business,
                Mappers.getMapper(ShiftGroupCalendarInstanceConvert.class), mock(IShiftRuleService.class), mock(ShiftGroupCalendarInstanceMapper.class));
        var query = new ShiftGroupCalendarInstanceDTO();
        query.setCalDateStart(LocalDate.of(2026, 11, 1));
        query.setCalDateEnd(LocalDate.of(2026, 11, 30));
        query.setGeneratedAt("08:00-12:00 / 13:00-17:00");
        service.selectExportDataByQuery(query);
        assertEquals(ShiftGroupCalendarInstanceDTO.class, service.getQueryClass());
        verify(business).selectShiftGroupCalendarInstanceList(same(query));
    }

    /**
     * 构造具有独立编码名称的班次规则。
     *
     * @param id 技术标识
     * @return 班次规则
     */
    private ShiftRuleVO shift(Long id) {
        var rule = new ShiftRuleVO();
        rule.setId(id);
        rule.setShiftCode("DAY");
        rule.setShiftName("白班");
        rule.setShiftHoursPerDay(new BigDecimal("8.0000"));
        return rule;
    }
    /**
     * 规则关联列权限对应 Excel 可读描述，不能丢失必填导入列。
     */
    @Test
    void mapsRuleColumnPermissionToReadableExcelField() {
        var service = new ShiftGroupCalendarInstanceExcelService(mock(IShiftGroupCalendarInstanceService.class),
                Mappers.getMapper(ShiftGroupCalendarInstanceConvert.class), mock(IShiftRuleService.class),
                mock(ShiftGroupCalendarInstanceMapper.class));
        var fields = ReflectionTestUtils.<List<ExcelFieldDefinition>>invokeMethod(service, "resolveExcelFields", Set.of("shiftRuleCode", "shiftRuleName"), Excel.Type.EXPORT);
        assertEquals(2, fields.size());
        assertEquals("shiftRuleCode", fields.get(0).fieldName());
        assertEquals("shiftRuleName", fields.get(1).fieldName());
        var item = new ShiftGroupCalendarInstance();
        item.setCalDate(LocalDate.of(2026, 11, 11));
        item.setShiftRuleId(11L);
        assertEquals("2026-11-11|11", service.getBatchUniqueValue(item, null));
    }
}
