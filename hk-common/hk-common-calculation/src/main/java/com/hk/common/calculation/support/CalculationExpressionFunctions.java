package com.hk.common.calculation.support;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 计算表达式白名单函数。
 *
 * @author hk
 * @date 2026-08-19 17:00:00
 */
public final class CalculationExpressionFunctions {

    /**
     * 禁止实例化函数工具类。
     */
    private CalculationExpressionFunctions() {
    }

    /**
     * 按指定小数位数进行四舍五入。
     *
     * @param value 数值
     * @param scale 小数位数
     * @return 四舍五入结果
     */
    public static Object round(Object value, Object scale) {
        return decimal(value).setScale(Integer.parseInt(String.valueOf(scale)), RoundingMode.HALF_UP);
    }

    /**
     * 返回两个数值中的较小值。
     *
     * @param left  左侧数值
     * @param right 右侧数值
     * @return 较小值
     */
    public static Object min(Object left, Object right) {
        return decimal(left).min(decimal(right));
    }

    /**
     * 返回两个数值中的较大值。
     *
     * @param left  左侧数值
     * @param right 右侧数值
     * @return 较大值
     */
    public static Object max(Object left, Object right) {
        return decimal(left).max(decimal(right));
    }

    /**
     * 返回数值的绝对值。
     *
     * @param value 数值
     * @return 绝对值
     */
    public static Object abs(Object value) {
        return decimal(value).abs();
    }

    /**
     * 将输入值转换为高精度数值。
     *
     * @param value 输入值
     * @return 高精度数值
     */
    private static BigDecimal decimal(Object value) {
        return value instanceof BigDecimal decimal ? decimal : new BigDecimal(String.valueOf(value));
    }
}
