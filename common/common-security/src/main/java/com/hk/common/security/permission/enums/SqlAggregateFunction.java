package com.hk.common.security.permission.enums;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 数据权限 SQL 解析支持识别的聚合函数，枚举名称与数据库函数名称一致。
 *
 * @author hk
 * @date 2026-10-15 17:00:00
 */
public enum SqlAggregateFunction {

    /**
     * 统计数量。
     */
    COUNT,

    /**
     * 求和。
     */
    SUM,

    /**
     * 平均值。
     */
    AVG,

    /**
     * 最小值。
     */
    MIN,

    /**
     * 最大值。
     */
    MAX,

    /**
     * 分组字符串连接。
     */
    GROUP_CONCAT,

    /**
     * 字符串聚合。
     */
    STRING_AGG,

    /**
     * 数组聚合。
     */
    ARRAY_AGG,

    /**
     * JSON 数组聚合。
     */
    JSON_ARRAYAGG,

    /**
     * JSON 对象聚合。
     */
    JSON_OBJECTAGG,

    /**
     * 总体标准差的简写。
     */
    STD,

    /**
     * 标准差。
     */
    STDDEV,

    /**
     * 总体标准差。
     */
    STDDEV_POP,

    /**
     * 样本标准差。
     */
    STDDEV_SAMP,

    /**
     * 总体方差。
     */
    VAR_POP,

    /**
     * 样本方差。
     */
    VAR_SAMP,

    /**
     * 方差。
     */
    VARIANCE,

    /**
     * 按位与聚合。
     */
    BIT_AND,

    /**
     * 按位或聚合。
     */
    BIT_OR,

    /**
     * 按位异或聚合。
     */
    BIT_XOR,

    /**
     * 布尔与聚合。
     */
    BOOL_AND,

    /**
     * 布尔或聚合。
     */
    BOOL_OR,

    /**
     * 判断分组内布尔条件是否全部成立。
     */
    EVERY;

    /**
     * 由枚举名称生成的只读函数索引，避免逐次遍历或通过异常判断普通函数。
     */
    private static final Set<String> FUNCTION_NAMES = Arrays.stream(values())
            .map(Enum::name)
            .collect(Collectors.toUnmodifiableSet());

    /**
     * 忽略大小写判断名称是否属于已支持的聚合函数。
     *
     * @param functionName SQL 函数名称
     * @return 名称对应聚合函数时返回真，空值或未知名称返回假
     */
    public static boolean matches(String functionName) {
        return functionName != null && FUNCTION_NAMES.contains(functionName.toUpperCase(Locale.ROOT));
    }
}
