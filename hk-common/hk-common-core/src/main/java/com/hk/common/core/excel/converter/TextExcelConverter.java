package com.hk.common.core.excel.converter;

/**
 * Excel文本转换器。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public class TextExcelConverter implements ExcelConverter {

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
