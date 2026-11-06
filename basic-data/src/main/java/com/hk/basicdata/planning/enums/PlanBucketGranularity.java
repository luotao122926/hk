package com.hk.basicdata.planning.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 计划时间粒度。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public enum PlanBucketGranularity implements BaseCodeEnum {

    /**
     * 日。
     */
    DAY("日"),

    /**
     * 周。
     */
    WEEK("周");

    /**
     * 中文名称。
     */
    private String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    PlanBucketGranularity(String value) {
        this.value = value;
    }

    /**
     * 获取存储编码。
     *
     * @return 英文编码
     */
    @Override
    public String getCode() {
        return name();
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
        return String.class.getSimpleName();
    }
}

