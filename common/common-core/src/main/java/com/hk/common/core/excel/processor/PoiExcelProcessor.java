package com.hk.common.core.excel.processor;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.poi.ExcelUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 基于Apache POI的Excel文件处理器。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
@Component
public class PoiExcelProcessor implements ExcelProcessor {

    /**
     * 获取处理器类型。
     *
     * @return POI处理器类型
     */
    @Override
    public ExcelProcessorType getType() {
        return ExcelProcessorType.POI;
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
        ExcelUtil<T> util = new ExcelUtil<>(modelClass);
        if (fields != null && !fields.isEmpty()) {
            util.showColumn(fields.stream()
                    .map(ExcelFieldDefinition::fieldName)
                    .toArray(String[]::new));
        }
        return util.importExcel(inputStream);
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
        validateFields(fields);
        ExcelUtil<T> util = new ExcelUtil<>(modelClass);
        util.showColumnStrict(fields.stream()
                .map(ExcelFieldDefinition::fieldName)
                .toArray(String[]::new));
        util.exportExcel(response, data == null ? new ArrayList<>() : data, sheetName);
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
     * 校验导出字段。
     *
     * @param fields Excel字段集合
     */
    private void validateFields(List<ExcelFieldDefinition> fields) {
        if (fields == null || fields.isEmpty()) {
            throw new ServiceException("当前页面没有可导出的列权限");
        }
    }
}
