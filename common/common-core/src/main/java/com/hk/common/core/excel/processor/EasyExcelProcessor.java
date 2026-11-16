package com.hk.common.core.excel.processor;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.handler.WriteHandler;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.ExcelConverter;
import com.hk.common.core.excel.converter.ExcelConverterFactory;
import com.hk.common.core.exception.ServiceException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.*;

/**
 * 基于EasyExcel的Excel文件处理器。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
@Component
public class EasyExcelProcessor implements ExcelProcessor {

    /**
     * EasyExcel写处理器注册器。
     */
    private final EasyExcelWriteHandlerRegistry writeHandlerRegistry;

    /**
     * 创建EasyExcel文件处理器。
     *
     * @param writeHandlerRegistry EasyExcel写处理器注册器
     */
    public EasyExcelProcessor(EasyExcelWriteHandlerRegistry writeHandlerRegistry) {
        this.writeHandlerRegistry = writeHandlerRegistry;
    }

    /**
     * 获取处理器类型。
     *
     * @return EasyExcel处理器类型
     */
    @Override
    public ExcelProcessorType getType() {
        return ExcelProcessorType.EASY_EXCEL;
    }

    /**
     * 导入Excel文件。
     *
     * @param inputStream 文件输入流
     * @param modelClass  Excel模型类型
     * @param fields      已完成权限过滤的字段
     * @param <T>         Excel模型类型
     * @return Excel模型集合
     * @throws IOException 文件读取失败时抛出
     */
    @Override
    public <T> List<T> importExcel(InputStream inputStream, Class<T> modelClass,
                                   List<ExcelFieldDefinition> fields) throws IOException {
        List<T> result = new ArrayList<>();
        Map<Integer, String> headers = new HashMap<>();
        AnalysisEventListener<Map<Integer, String>> listener =
                new AnalysisEventListener<>() {
                    @Override
                    public void invokeHeadMap(Map<Integer, String> headMap,
                                              AnalysisContext context) {
                        headers.putAll(headMap);
                    }

                    @Override
                    public void invoke(Map<Integer, String> data,
                                       AnalysisContext context) {
                        try {
                            T target = modelClass.getDeclaredConstructor().newInstance();
                            for (ExcelFieldDefinition definition : fields) {
                                Integer columnIndex = findColumn(headers, definition);
                                if (columnIndex != null && data.containsKey(columnIndex)) {
                                    setValue(target, definition, data.get(columnIndex));
                                }
                            }
                            result.add(target);
                        } catch (ReflectiveOperationException ex) {
                            throw new ServiceException("EasyExcel模型创建失败: " + ex.getMessage());
                        }
                    }

                    @Override
                    public void doAfterAllAnalysed(AnalysisContext context) {
                    }
                };
        EasyExcel.read(inputStream)
                .headRowNumber(1)
                .registerReadListener(listener)
                .sheet()
                .doRead();
        return result;
    }

    /**
     * 导出Excel文件。
     *
     * @param response   HTTP响应
     * @param data       导出数据
     * @param modelClass Excel模型类型
     * @param sheetName  工作表名称
     * @param fields     已完成权限过滤的字段
     * @param <T>        Excel模型类型
     * @throws IOException 文件写出失败时抛出
     */
    @Override
    public <T> void exportExcel(HttpServletResponse response, List<T> data,
                                Class<T> modelClass, String sheetName,
                                List<ExcelFieldDefinition> fields) throws IOException {
        if (fields == null || fields.isEmpty()) {
            throw new ServiceException("当前页面没有可导出的列权限");
        }
        List<List<String>> head = fields.stream()
                .map(definition -> List.of(definition.headerName()))
                .toList();
        List<List<Object>> rows = new ArrayList<>();
        if (data != null) {
            for (T item : data) {
                List<Object> row = new ArrayList<>();
                for (ExcelFieldDefinition definition : fields) {
                    row.add(formatValue(readValue(item, definition), definition));
                }
                rows.add(row);
            }
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment;filename="
                + URLEncoder.encode(sheetName + ".xlsx", StandardCharsets.UTF_8));
        ExcelWriterBuilder writerBuilder = EasyExcel.write(response.getOutputStream());
        for (WriteHandler handler : writeHandlerRegistry.register(fields, rows)) {
            writerBuilder.registerWriteHandler(handler);
        }
        writerBuilder.head(head).sheet(sheetName).doWrite(rows);
    }

    /**
     * 导出Excel模板。
     *
     * @param response   HTTP响应
     * @param modelClass Excel模型类型
     * @param sheetName  工作表名称
     * @param fields     已完成权限过滤的字段
     * @param <T>        Excel模型类型
     * @throws IOException 文件写出失败时抛出
     */
    @Override
    public <T> void exportTemplate(HttpServletResponse response, Class<T> modelClass,
                                   String sheetName, List<ExcelFieldDefinition> fields)
            throws IOException {
        exportExcel(response, new ArrayList<>(), modelClass, sheetName, fields);
    }

    /**
     * 根据表头查找字段对应的列下标。
     *
     * @param headers 表头集合
     * @param field   字段定义
     * @return 列下标
     */
    private Integer findColumn(Map<Integer, String> headers, ExcelFieldDefinition field) {
        for (Map.Entry<Integer, String> entry : headers.entrySet()) {
            if (field.headerName().equals(entry.getValue())
                    || field.fieldName().equals(entry.getValue())) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * 将字符串单元格转换为字段类型并写入对象。
     *
     * @param target     目标对象
     * @param definition 字段定义
     * @param value      单元格值
     */
    private void setValue(Object target, ExcelFieldDefinition definition, String value) {
        try {
            Field field = definition.field();
            field.setAccessible(true);
            field.set(target, convertValue(value, field, definition.excel()));
        } catch (IllegalAccessException ex) {
            throw new ServiceException("EasyExcel字段写入失败: " + definition.fieldName());
        }
    }

    /**
     * 读取对象字段值。
     *
     * @param target     数据对象
     * @param definition 字段定义
     * @return 字段值
     */
    private Object readValue(Object target, ExcelFieldDefinition definition) {
        try {
            Field field = definition.field();
            field.setAccessible(true);
            return field.get(target);
        } catch (IllegalAccessException ex) {
            throw new ServiceException("EasyExcel字段读取失败: " + definition.fieldName());
        }
    }

    /**
     * 转换导出值。
     *
     * @param value      值
     * @param definition Excel字段定义
     * @return 转换后的值
     */
    private Object formatValue(Object value, ExcelFieldDefinition definition) {
        if (value == null) {
            return null;
        }
        Excel excel = definition.excel();
        if (excel == null) {
            return value;
        }
        ExcelConverter converter = ExcelConverterFactory.get(excel);
        Object formattedValue = converter.exportValue(value, definition.field(), excel);
        if (!excel.dateFormat().isEmpty()) {
            if (formattedValue instanceof Date date) {
                return new SimpleDateFormat(excel.dateFormat()).format(date);
            }
            if (formattedValue instanceof LocalDateTime dateTime) {
                return dateTime.format(DateTimeFormatter.ofPattern(excel.dateFormat()));
            }
            if (formattedValue instanceof LocalDate date) {
                return date.format(DateTimeFormatter.ofPattern(excel.dateFormat()));
            }
        }
        return formattedValue;
    }

    /**
     * 转换导入值。
     *
     * @param value 单元格值
     * @param field Java字段
     * @param excel 自定义Excel注解
     * @return 转换后的值
     */
    private Object convertValue(String value, Field field, Excel excel) {
        String source = value == null ? "" : value;
        if (excel == null) {
            return source;
        }
        ExcelConverter converter = ExcelConverterFactory.get(excel);
        Object converted = converter.importValue(source, field, excel);
        if (converter.isFinalImportValue()) {
            return converted;
        }
        source = String.valueOf(converted);
        Class<?> fieldType = field.getType();
        if (String.class == fieldType) {
            return source;
        }
        if (Integer.class == fieldType || Integer.TYPE == fieldType) {
            return source.isEmpty() ? null : Integer.valueOf(source);
        }
        if (Long.class == fieldType || Long.TYPE == fieldType) {
            return source.isEmpty() ? null : Long.valueOf(source);
        }
        if (Double.class == fieldType || Double.TYPE == fieldType) {
            return source.isEmpty() ? null : Double.valueOf(source);
        }
        if (BigDecimal.class == fieldType) {
            return source.isEmpty() ? null : new BigDecimal(source);
        }
        if (Boolean.class == fieldType || Boolean.TYPE == fieldType) {
            return Boolean.valueOf(source);
        }
        if (Date.class == fieldType) {
            return com.hk.common.core.utils.DateUtils.parseDate(source);
        }
        if (LocalDateTime.class == fieldType) {
            if (source.isBlank()) {
                return null;
            }
            return LocalDateTime.parse(source, DateTimeFormatter.ofPattern(
                    excel.dateFormat().isEmpty()
                            ? "yyyy-MM-dd HH:mm:ss" : excel.dateFormat()));
        }
        if (LocalDate.class == fieldType) {
            if (source.isBlank()) {
                return null;
            }
            return LocalDate.parse(source, DateTimeFormatter.ofPattern(
                            excel.dateFormat().isEmpty()
                                    ? "uuuu-MM-dd" : excel.dateFormat().replace("yyyy", "uuuu"))
                    .withResolverStyle(ResolverStyle.STRICT));
        }
        return source;
    }
}
