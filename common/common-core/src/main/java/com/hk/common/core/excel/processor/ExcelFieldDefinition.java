package com.hk.common.core.excel.processor;

import com.hk.common.core.excel.annotation.Excel;

import java.lang.reflect.Field;

/**
 * Excel字段定义。
 *
 * @param fieldName  Java属性名称。
 * @param headerName Excel表头名称。
 * @param order      字段排序号。
 * @param field      Java字段。
 * @param excel      当前字段的自定义Excel注解，可为空。
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public record ExcelFieldDefinition(String fieldName, String headerName, int order, Field field, Excel excel) {

    /**
     * 构造Excel字段定义。
     *
     * @param fieldName  Java属性名称
     * @param headerName Excel表头名称
     * @param order      字段排序号
     * @param field      Java字段
     * @param excel      自定义Excel注解
     */
    public ExcelFieldDefinition {
    }

    /**
     * 获取Java属性名称。
     *
     * @return Java属性名称
     */
    @Override
    public String fieldName() {
        return fieldName;
    }

    /**
     * 获取Excel表头名称。
     *
     * @return Excel表头名称
     */
    @Override
    public String headerName() {
        return headerName;
    }

    /**
     * 获取字段排序号。
     *
     * @return 字段排序号
     */
    @Override
    public int order() {
        return order;
    }

    /**
     * 获取Java字段。
     *
     * @return Java字段
     */
    @Override
    public Field field() {
        return field;
    }

    /**
     * 获取自定义Excel注解。
     *
     * @return 自定义Excel注解，没有注解时返回空
     */
    @Override
    public Excel excel() {
        return excel;
    }
}
