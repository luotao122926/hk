package com.hk.basicdata.inventory.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 在制状态。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public enum WipStatus implements BaseCodeEnum {

    /**
     * 已下达。
     */
    RELEASED("已下达"),

    /**
     * 加工中。
     */
    PROCESSING("加工中"),

    /**
     * 已完工未入库。
     */
    COMPLETED("已完工未入库");

    /**
     * 中文名称。
     */
    private final String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    WipStatus(String value) {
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


