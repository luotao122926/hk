package com.hk.basicdata.calendar;

import com.hk.basicdata.calendar.convert.ExceptionCalendarConvert;
import com.hk.basicdata.calendar.convert.HolidayRuleConvert;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.domain.excel.ExceptionCalendarExcel;
import com.hk.basicdata.calendar.domain.excel.HolidayRuleExcel;
import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.utils.poi.ExcelUtil;
import jakarta.validation.Validation;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证两类日历日期模式强类型改造后的接口、模型转换及表格导入导出契约。
 *
 * @author hk
 * @date 2026-11-11 16:00:28
 */
class ExceptionCalendarRecurrenceTypeTest {

    /**
     * 三种日期模式保持原有接口编码，实体、请求和返回对象之间使用同一枚举。
     *
     * @param mode 日期模式
     */
    @ParameterizedTest
    @EnumSource(ExceptionCalendarRecurrenceType.class)
    void preservesJsonCodesAndModelConversions(ExceptionCalendarRecurrenceType mode) {
        var mapper = JsonMapper.builder().build();
        String json = "{\"recurrenceType\":\"" + mode.getCode() + "\"}";
        var exceptionDto = mapper.readValue(json, ExceptionCalendarDTO.class);
        var holidayDto = mapper.readValue(json, HolidayRuleDTO.class);
        assertSame(mode, exceptionDto.getRecurrenceType());
        assertSame(mode, holidayDto.getRecurrenceType());
        var exceptionConvert = Mappers.getMapper(ExceptionCalendarConvert.class);
        var holidayConvert = Mappers.getMapper(HolidayRuleConvert.class);
        var exceptionEntity = exceptionConvert.toEntity(exceptionDto);
        var holidayEntity = holidayConvert.toEntity(holidayDto);
        assertSame(mode, exceptionEntity.getRecurrenceType());
        assertSame(mode, holidayEntity.getRecurrenceType());
        assertSame(mode, exceptionConvert.toDto(exceptionEntity).getRecurrenceType());
        assertSame(mode, holidayConvert.toDto(holidayEntity).getRecurrenceType());
        assertSame(mode, exceptionConvert.fromExcel(exceptionConvert.toExcel(exceptionEntity)).getRecurrenceType());
        assertSame(mode, holidayConvert.fromExcel(holidayConvert.toExcel(holidayEntity)).getRecurrenceType());
        assertEquals(mode.getCode(), mapper.valueToTree(exceptionConvert.toVo(exceptionEntity)).get("recurrenceType").asText());
        assertEquals(mode.getCode(), mapper.valueToTree(holidayConvert.toVo(holidayEntity)).get("recurrenceType").asText());
    }

    /**
     * 非法名称、空字符串、枚举序号及非字符串值不能作为日期模式入参。
     *
     * @param value 非法的日期模式 JSON 值
     */
    @ParameterizedTest
    @ValueSource(strings = {"\"DAILY\"", "\"\"", "\"0\"", "0", "1", "2", "-1", "true", "{}"})
    void rejectsInvalidJsonModes(String value) {
        var mapper = JsonMapper.builder().build();
        String json = "{\"recurrenceType\":" + value + "}";
        assertThrows(RuntimeException.class, () -> mapper.readValue(json, ExceptionCalendarDTO.class));
        assertThrows(RuntimeException.class, () -> mapper.readValue(json, HolidayRuleDTO.class));
    }

    /**
     * 空枚举仍由字段必填校验拒绝，公共选项接口继续发现同一组编码和中文名称。
     */
    @Test
    void requiresModeAndPreservesEnumDiscovery() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertEquals("日期模式不能为空", validator.validateProperty(new ExceptionCalendarDTO(), "recurrenceType")
                    .iterator().next().getMessage());
            assertEquals("日期模式不能为空", validator.validateProperty(new HolidayRuleDTO(), "recurrenceType")
                    .iterator().next().getMessage());
        }
        var enums = new CommonEnumFactory();
        enums.init();
        var options = enums.getByName(ExceptionCalendarRecurrenceType.class.getSimpleName());
        assertEquals(List.of("ONCE", "WEEKLY", "MONTHLY"), options.stream().map(BaseCodeEnum::getCode).toList());
        assertEquals(List.of("指定日期", "每周", "每月"), options.stream().map(BaseCodeEnum::getValue).toList());
    }

    /**
     * 两类日历使用真实表格导入导出，兼容英文编码和中文名称并输出中文名称。
     *
     * @param mode 日期模式
     * @throws IOException 表格读写失败时抛出
     */
    @ParameterizedTest
    @EnumSource(ExceptionCalendarRecurrenceType.class)
    void preservesExcelCodesAndLabels(ExceptionCalendarRecurrenceType mode) throws IOException {
        assertExcelRoundTrip(ExceptionCalendarExcel.class, ExceptionCalendarExcel::getRecurrenceType, mode);
        assertExcelRoundTrip(HolidayRuleExcel.class, HolidayRuleExcel::getRecurrenceType, mode);
    }

    /**
     * 校验日期模式列经公共表格工具导入为枚举、导出为中文展示值。
     *
     * @param modelType 导入导出模型类型
     * @param getter 日期模式读取函数
     * @param mode 日期模式
     * @param <T> 导入导出模型类型
     * @throws IOException 表格读写失败时抛出
     */
    private <T> void assertExcelRoundTrip(Class<T> modelType, Function<T, ExceptionCalendarRecurrenceType> getter,
                                         ExceptionCalendarRecurrenceType mode) throws IOException {
        byte[] content;
        try (var workbook = new XSSFWorkbook(); var output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("日期模式");
            sheet.createRow(0).createCell(0).setCellValue("日期模式");
            sheet.createRow(1).createCell(0).setCellValue(mode.getCode());
            sheet.createRow(2).createCell(0).setCellValue(mode.getValue());
            workbook.write(output);
            content = output.toByteArray();
        }
        var rows = new ExcelUtil<>(modelType).importExcel(new ByteArrayInputStream(content));
        assertEquals(2, rows.size());
        rows.forEach(row -> assertSame(mode, getter.apply(row)));
        var response = new MockHttpServletResponse();
        new ExcelUtil<>(modelType).exportExcel(response, rows, "日期模式");
        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(response.getContentAsByteArray()))) {
            var sheet = workbook.getSheetAt(0);
            int column = -1;
            for (var cell : sheet.getRow(0)) {
                if ("日期模式".equals(cell.getStringCellValue())) column = cell.getColumnIndex();
            }
            assertTrue(column >= 0);
            assertEquals(mode.getValue(), sheet.getRow(1).getCell(column).getStringCellValue());
            assertEquals(mode.getValue(), sheet.getRow(2).getCell(column).getStringCellValue());
        }
    }
}
