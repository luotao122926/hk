package com.hk.basicdata.organization.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 组织业务类型，独立于组织层级。
 *
 * @author hk
 * @date 2026-12-01 09:30:00
 */
public enum OrganizationType implements BaseCodeEnum {

    /**
     * 集团。
     */
    GROUP("集团"),

    /**
     * 子公司。
     */
    SUBSIDIARY("子公司"),

    /**
     * 生产部门。
     */
    PRODUCTION_DEPARTMENT("生产部门");

    /**
     * 类型中文名称。
     */
    private final String value;

    /**
     * 创建组织类型。
     *
     * @param value 中文名称
     */
    OrganizationType(String value) {
        this.value = value;
    }

    /**
     * 获取数据库与接口使用的稳定编码。
     *
     * @return 类型编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取类型中文名称。
     *
     * @return 中文名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取类型编码的数据类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return String.class.getSimpleName();
    }
}
