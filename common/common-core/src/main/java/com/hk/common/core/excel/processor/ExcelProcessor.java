package com.hk.common.core.excel.processor;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Excel文件处理器。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public interface ExcelProcessor {

    /**
     * 获取处理器类型。
     *
     * @return 处理器类型
     */
    ExcelProcessorType getType();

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
    <T> List<T> importExcel(InputStream inputStream, Class<T> modelClass,
                            List<ExcelFieldDefinition> fields) throws IOException;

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
    <T> void exportExcel(HttpServletResponse response, List<T> data,
                         Class<T> modelClass, String sheetName,
                         List<ExcelFieldDefinition> fields) throws IOException;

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
    <T> void exportTemplate(HttpServletResponse response, Class<T> modelClass,
                            String sheetName, List<ExcelFieldDefinition> fields)
            throws IOException;
}
