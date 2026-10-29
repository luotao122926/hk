package com.hk.common.core.enums;

/**
 * 使用 Y、N 存储的通用是否标识，兼容字典默认项和系统内置配置。
 *
 * @author hk
 * @date 2026-10-28 12:00:00
 */
public enum YesNoFlag implements BaseCodeEnum {

    /**
     * 是。
     */
    YES("Y", "是"),

    /**
     * 否。
     */
    NO("N", "否");

    /**
     * 数据库存储编码。
     */
    private final String code;

    /**
     * 展示名称。
     */
    private final String value;

    /**
     * 创建枚举映射。
     *
     * @param code  存储编码
     * @param value 展示名称
     */
    YesNoFlag(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 获取存储编码。
     *
     * @return 存储编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取展示名称。
     *
     * @return 展示名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码的数据类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
