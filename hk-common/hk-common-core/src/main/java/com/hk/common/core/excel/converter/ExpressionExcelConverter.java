package com.hk.common.core.excel.converter;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.utils.poi.ExcelUtil;

import java.lang.reflect.Field;

/**
 * Excel表达式转换器。
 *
 * <p>通过注解args的第一个参数声明编码与展示值映射，例如
 * {@code args = {"0=男,1=女"}}。</p>
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public class ExpressionExcelConverter implements ExcelConverter {

    /**
     * 将编码转换为展示值。
     *
     * @param value 字段值
     * @param field Java字段
     * @param excel Excel注解
     * @return 展示值
     */
    @Override
    public Object exportValue(Object value, Field field, Excel excel) {
        String expression = resolveExpression(excel);
        return expression.isEmpty() || value == null
                ? value
                : ExcelUtil.convertByExp(String.valueOf(value), expression, resolveSeparator(excel));
    }

    /**
     * 将展示值转换为编码。
     *
     * @param value 单元格值
     * @param field Java字段
     * @param excel Excel注解
     * @return 编码值
     */
    @Override
    public Object importValue(Object value, Field field, Excel excel) {
        String expression = resolveExpression(excel);
        return expression.isEmpty() || value == null
                ? value
                : ExcelUtil.reverseByExp(String.valueOf(value), expression, resolveSeparator(excel));
    }

    /**
     * 获取表达式配置。
     *
     * @param excel Excel注解
     * @return 表达式
     */
    private String resolveExpression(Excel excel) {
        return excel.args().length == 0 ? "" : excel.args()[0];
    }

    /**
     * 获取表达式分隔符。
     *
     * @param excel Excel注解
     * @return 分隔符
     */
    private String resolveSeparator(Excel excel) {
        return excel.args().length < 2 || excel.args()[1].isEmpty() ? "," : excel.args()[1];
    }
}
