package com.hk.basicdata.planning.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 计划地点业务类型枚举。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
public enum PlanLocationType implements BaseCodeEnum {

    /**
     * 工厂。
     */
    FACTORY("工厂"),

    /**
     * 仓。
     */
    WAREHOUSE("仓"),

    /**
     * 配送中心。
     */
    DC("DC");

    /**
     * 地点类型编码。
     */
    private final String code;

    /**
     * 创建地点类型。
     *
     * @param code 业务编码
     */
    PlanLocationType(String code) {
        this.code = code;
    }

    /**
     * 获取业务编码。
     *
     * @return 类型编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取展示名称。
     *
     * @return 类型名称
     */
    @Override
    public String getValue() {
        return code;
    }

    /**
     * 获取编码值类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return String.class.getSimpleName();
    }
}

