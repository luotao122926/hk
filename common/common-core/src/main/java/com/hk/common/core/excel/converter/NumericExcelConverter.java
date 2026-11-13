package com.hk.common.core.excel.converter;

import com.hk.common.core.excel.enums.ExcelCellType;

/**
 * Excel数值转换器。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public class NumericExcelConverter implements ExcelConverter {

    /**
     * 获取数值单元格类型。
     *
     * @return 数值类型
     */
    @Override
    public ExcelCellType cellType() {
        return ExcelCellType.NUMERIC;
    }
}
