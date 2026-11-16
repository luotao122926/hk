package com.hk.common.core.excel.converter;

import com.hk.common.core.excel.enums.ExcelCellType;

import com.hk.common.core.excel.annotation.Excel;

import java.lang.reflect.Field;

/**
 * Excel字段转换器。
 *
 * <p>转换器同时负责字段值的导入、导出转换以及单元格类型声明。
 * 业务模型只需要在{@link Excel}中指定转换器类型，即可扩展新的转换规则。</p>
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public interface ExcelConverter {

    /**
     * 转换导出值。
     *
     * @param value 字段值
     * @param field Java字段
     * @param excel Excel注解
     * @return Excel展示值
     */
    default Object exportValue(Object value, Field field, Excel excel) {
        return value;
    }

    /**
     * 转换导入值。
     *
     * @param value 单元格值
     * @param field Java字段
     * @param excel Excel注解
     * @return Java字段值
     */
    default Object importValue(Object value, Field field, Excel excel) {
        return value;
    }

    /**
     * 获取单元格类型。
     *
     * @return 单元格类型
     */
    default ExcelCellType cellType() {
        return ExcelCellType.AUTO;
    }

    /**
     * 判断导入值是否已经完成目标字段类型转换。
     *
     * @return 是否直接写入字段
     */
    default boolean isFinalImportValue() {
        return false;
    }
}
