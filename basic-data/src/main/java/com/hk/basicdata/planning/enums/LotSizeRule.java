package com.hk.basicdata.planning.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 计划批量规则。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public enum LotSizeRule implements BaseCodeEnum {

    /**
     * 按需批量。
     */
    LFL("按需批量"),

    /**
     * 固定批量。
     */
    FOQ("固定批量"),

    /**
     * 期间批量。
     */
    POQ("期间批量");

    /**
     * 中文名称。
     */
    private final String value;

    /**
     * 创建业务枚举。
     *
     * @param value 中文名称
     */
    LotSizeRule(String value) {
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

