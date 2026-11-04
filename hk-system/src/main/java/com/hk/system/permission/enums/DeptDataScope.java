package com.hk.system.permission.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 部门数据权限范围，编码与现有数据库及接口保持一致。
 *
 * @author hk
 * @date 2026-10-15 14:34:55
 */
public enum DeptDataScope implements BaseCodeEnum {

    /**
     * 全部数据。
     */
    ALL("1", "全部数据权限"),

    /**
     * 自定义部门。
     */
    CUSTOM("2", "自定义数据权限"),

    /**
     * 本部门。
     */
    DEPT("3", "本部门数据权限"),

    /**
     * 本部门及下级。
     */
    DEPT_AND_CHILD("4", "本部门及以下数据权限"),

    /**
     * 仅本人。
     */
    SELF("5", "仅本人数据权限");

    /**
     * 数据范围编码。
     */
    private final String code;

    /**
     * 数据范围名称。
     */
    private final String value;

    /**
     * 创建部门数据范围。
     *
     * @param code  数据范围编码
     * @param value 数据范围名称
     */
    DeptDataScope(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 根据编码查找数据范围，供调用方校验有效性。
     *
     * @param code 数据范围编码
     * @return 对应数据范围，编码为空或不受支持时返回空
     */
    public static DeptDataScope fromCode(String code) {
        for (DeptDataScope scope : values()) {
            if (scope.code.equals(code)) {
                return scope;
            }
        }
        return null;
    }

    /**
     * 获取兼容数据库和接口的数据范围编码。
     *
     * @return 数据范围编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取数据范围展示名称。
     *
     * @return 数据范围名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取枚举编码的值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return String.class.getSimpleName();
    }
}
