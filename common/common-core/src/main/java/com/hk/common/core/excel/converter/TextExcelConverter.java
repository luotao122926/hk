package com.hk.common.core.excel.converter;

import com.hk.common.core.excel.enums.ExcelCellType;

import com.hk.common.core.excel.annotation.Excel;

import java.lang.reflect.Field;
import java.math.BigDecimal;

/**
 * Excel文本转换器。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public class TextExcelConverter implements ExcelConverter {

    /**
     * 将文本列显式写为字符串，避免高精度数值被 Excel 数字单元格截断。
     *
     * @param value 原始字段值
     * @param field 模型字段
     * @param excel 字段注解
     * @return 文本值，空值保持为空
     */
    @Override
    public Object exportValue(Object value, Field field, Excel excel) {
        if (value == null) {
            return null;
        }
        return value instanceof BigDecimal decimal ? decimal.toPlainString() : String.valueOf(value);
    }

    /**
     * 获取文本单元格类型。
     *
     * @return 文本类型
     */
    @Override
    public ExcelCellType cellType() {
        return ExcelCellType.TEXT;
    }
}
