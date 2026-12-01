package com.hk.basicdata.material.convert;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.core.exception.ServiceException;

import java.lang.reflect.Field;
import java.math.BigDecimal;

/**
 * 组数导入转换，严格校验正整数并保持数值单元格导出。
 *
 * @author hk
 * @date 2026-12-01 09:01:38
 */
public class ItemGroupCountExcelConverter extends NumericExcelConverter {

    /**
     * 精确转换组数，拒绝小数、非法文本或超出业务范围的数值。
     *
     * @param value 单元格值，空白保留为空
     * @param field 组数字段
     * @param excel 字段导入导出配置
     * @return 整数组数，空白返回空
     * @throws ServiceException 数值不是正整数时抛出
     */
    @Override
    public Object importValue(Object value, Field field, Excel excel) {
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        try {
            int count = new BigDecimal(value.toString().trim()).intValueExact();
            if (count < 1) {
                throw new ArithmeticException("组数超出范围");
            }
            return count;
        } catch (NumberFormatException | ArithmeticException exception) {
            throw new ServiceException("组数必须为正整数");
        }
    }

    /**
     * 标记已完成整数转换，防止导入引擎再次转换而改变值。
     *
     * @return 始终返回真
     */
    @Override
    public boolean isFinalImportValue() {
        return true;
    }
}
