package com.hk.system.api.user.enums;

import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.enums.CommonStatus;

/**
 * 用户状态枚举。
 *
 * @author hk
 * @date 2026-10-27 10:33:15
 */
public enum UserStatus implements BaseCodeEnum {

    /**
     * 正常用户。
     */
    OK(CommonStatus.ENABLED.getCode(), "正常", "String"),

    /**
     * 停用用户。
     */
    DISABLE(CommonStatus.DISABLED.getCode(), "停用", "String"),

    /**
     * 已删除用户。
     */
    DELETED("2", "删除", "String");

    /**
     * 状态编码。
     */
    private final String code;

    /**
     * 状态名称。
     */
    private final String value;

    /**
     * 状态值类型。
     */
    private final String valueType;

    /**
     * 创建用户状态。
     *
     * @param code      状态编码
     * @param value     状态名称
     * @param valueType 状态值类型
     */
    UserStatus(String code, String value, String valueType) {
        this.code = code;
        this.value = value;
        this.valueType = valueType;
    }

    /**
     * 获取用户状态编码。
     *
     * @return 状态编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取用户状态说明。
     *
     * @return 状态说明
     */
    public String getInfo() {
        return value;
    }

    /**
     * 获取用户状态名称。
     *
     * @return 状态名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取用户状态编码的值类型。
     *
     * @return 值类型名称
     */
    @Override
    public String getValueType() {
        return valueType;
    }
}
