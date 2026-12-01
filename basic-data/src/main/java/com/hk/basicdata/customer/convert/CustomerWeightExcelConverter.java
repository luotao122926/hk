package com.hk.basicdata.customer.convert;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.core.exception.ServiceException;

import java.lang.reflect.Field;
import java.math.BigDecimal;

/**
 * 客户权重导入转换，严格校验0至100的整数并保持数值单元格导出。
 *
 * @author hk
 * @date 2026-12-01 09:01:38
 */
public class CustomerWeightExcelConverter extends NumericExcelConverter {

    /**
     * 精确转换权重，拒绝小数、非法文本或超出业务范围的数值。
     *
     * @param value 单元格值，空白保留为空
     * @param field 权重字段
     * @param excel 字段导入导出配置
     * @return 整数权重，空白返回空
     * @throws ServiceException 数值不是0至100的整数时抛出
     */
    @Override
    public Object importValue(Object value, Field field, Excel excel) {
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        try {
            int weight = new BigDecimal(value.toString().trim()).intValueExact();
            if (weight < 0 || weight > 100) {
                throw new ArithmeticException("权重超出范围");
            }
            return weight;
        } catch (NumberFormatException | ArithmeticException exception) {
            throw new ServiceException("客户权重必须为0至100的整数");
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
