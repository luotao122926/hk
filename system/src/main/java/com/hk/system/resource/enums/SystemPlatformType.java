package com.hk.system.resource.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 系统平台类型，保持原有导入导出编码和展示名称。
 *
 * @author hk
 * @date 2026-10-28 12:00:00
 */
public enum SystemPlatformType implements BaseCodeEnum {

    /**
     * 系统管理平台。
     */
    SYSTEM("0", "System management"),

    /**
     * 业务平台。
     */
    BUSINESS("1", "Business platform");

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
    SystemPlatformType(String code, String value) {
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
