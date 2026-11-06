package com.hk.basicdata.resource.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 资源池耗材消耗基数类型，使用英文编码存储。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
public enum ConsumptionBaseType implements BaseCodeEnum {

    /**
     * 按产出量。
     */
    OUTPUT("OUTPUT", "按产出量"),

    /**
     * 按运行小时。
     */
    RUN_HOURS("RUN_HOURS", "按运行小时"),

    /**
     * 按维护次数。
     */
    MAINTENANCE("MAINTENANCE", "按维护次数");

    /**
     * 存储编码。
     */
    private final String code;

    /**
     * 展示名称。
     */
    private final String value;

    /**
     * 创建消耗基数类型。
     *
     * @param code 存储编码
     * @param value 展示名称
     */
    ConsumptionBaseType(String code, String value) {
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
     * 获取中文名称。
     *
     * @return 中文名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取编码类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return "String";
    }
}

