package com.hk.common.core.excel.converter;

import com.hk.common.core.excel.enums.ExcelCellType;

/**
 * Excel图片转换器。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public class ImageExcelConverter implements ExcelConverter {

    /**
     * 获取图片单元格类型。
     *
     * @return 图片类型
     */
    @Override
    public ExcelCellType cellType() {
        return ExcelCellType.IMAGE;
    }
}
