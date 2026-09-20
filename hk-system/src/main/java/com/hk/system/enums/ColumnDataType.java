package com.hk.system.enums;

/**
 * 页面列数据类型。
 *
 * @author hk
 * @date 2026-08-17 14:15:08
 */
public enum ColumnDataType {

    /**
     * 字符串。
     */
    STRING,

    /**
     * 数字。
     */
    NUMBER,

    /**
     * 枚举。
     */
    ENUM,

    /**
     * 数据库静态数组下拉选项。
     */
    ARRAY,

    /**
     * 后端接口下拉选项。
     */
    API,

    /**
     * 布尔值。
     */
    BOOLEAN,

    /**
     * 日期。
     */
    DATE,

    /**
     * 时间区间，查询参数分别使用列编码加 Start、End 后缀。
     */
    DATA_INTERVAL,

    /**
     * 日期时间。
     */
    DATETIME
}
