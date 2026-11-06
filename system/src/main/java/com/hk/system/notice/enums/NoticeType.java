package com.hk.system.notice.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 通知公告类型。
 *
 * @author hk
 * @date 2026-10-28 12:00:00
 */
public enum NoticeType implements BaseCodeEnum {

    /**
     * 通知。
     */
    NOTICE("1", "通知"),

    /**
     * 公告。
     */
    ANNOUNCEMENT("2", "公告");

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
    NoticeType(String code, String value) {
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
