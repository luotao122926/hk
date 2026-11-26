package com.hk.mps.outsourcing.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.ExcelConverter;
import com.hk.common.core.exception.ServiceException;
import java.lang.reflect.Field;
import java.math.BigDecimal;

/**
 * 外协产能数量的空值及斜杠导入导出转换。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
public class CapacityValueExcelConverter implements ExcelConverter {

    /**
     * 空数量导出斜杠，表示无限产能没有数量值。
     *
     * @param value 数量
     * @param field 模型字段
     * @param excel 字段配置
     * @return 数量或斜杠
     */
    @Override
    public Object exportValue(Object value, Field field, Excel excel) {
        return value == null ? "/" : value;
    }

    /**
     * 将空白和斜杠转换为空，其余值必须为十进制数字。
     *
     * @param value 单元格值
     * @param field 模型字段
     * @param excel 字段配置
     * @return 十进制数量或空
     * @throws ServiceException 单元格不是数字或斜杠时抛出
     */
    @Override
    public Object importValue(Object value, Field field, Excel excel) {
        if (value == null || value.toString().isBlank() || "/".equals(value.toString().trim())) {
            return null;
        }
        try {
            return new BigDecimal(value.toString().trim());
        } catch (NumberFormatException exception) {
            throw new ServiceException("产能值必须为数字、空白或/");
        }
    }

    /**
     * 导入结果已经转换为目标字段类型。
     *
     * @return 始终为真
     */
    @Override
    public boolean isFinalImportValue() {
        return true;
    }
}
