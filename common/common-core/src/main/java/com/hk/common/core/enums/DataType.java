package com.hk.common.core.enums;

/**
 * 公共字段数据类型，列配置、计算规则及数据权限共用稳定编码。
 *
 * @author hk
 * @date 2026-10-15 16:00:00
 */
public enum DataType implements BaseCodeEnum {

    /**
     * 字符串。
     */
    STRING("字符串"),

    /**
     * 数字。
     */
    NUMBER("数字"),

    /**
     * 枚举选项。
     */
    ENUM("枚举"),

    /**
     * 静态数组选项。
     */
    ARRAY("静态数组"),

    /**
     * 接口选项。
     */
    API("接口"),

    /**
     * 布尔值。
     */
    BOOLEAN("布尔值"),

    /**
     * 日期。
     */
    DATE("日期"),

    /**
     * 时间区间，查询参数使用字段编码加 Start、End 后缀。
     */
    DATA_INTERVAL("时间区间"),

    /**
     * 日期时间。
     */
    DATETIME("日期时间");

    /**
     * 类型名称。
     */
    private final String value;

    /**
     * 创建字段类型。
     *
     * @param value 类型名称
     */
    DataType(String value) {
        this.value = value;
    }

    /**
     * 获取与接口及数据库兼容的编码。
     *
     * @return 类型编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取展示名称。
     *
     * @return 类型名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取枚举编码的 Java 值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return String.class.getSimpleName();
    }
}
