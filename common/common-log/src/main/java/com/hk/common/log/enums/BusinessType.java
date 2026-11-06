package com.hk.common.log.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 业务操作类型
 *
 * @author hk
 */
public enum BusinessType implements BaseCodeEnum {
    /**
     * 其它
     */
    OTHER("0", "其它", "Integer"),

    /**
     * 新增
     */
    INSERT("1", "新增", "Integer"),

    /**
     * 修改
     */
    UPDATE("2", "修改", "Integer"),

    /**
     * 删除
     */
    DELETE("3", "删除", "Integer"),

    /**
     * 授权
     */
    GRANT("4", "授权", "Integer"),

    /**
     * 导出
     */
    EXPORT("5", "导出", "Integer"),

    /**
     * 导入
     */
    IMPORT("6", "导入", "Integer"),

    /**
     * 强退
     */
    FORCE("7", "强退", "Integer"),

    /**
     * 生成代码
     */
    GENCODE("8", "生成代码", "Integer"),

    /**
     * 清空数据
     */
    CLEAN("9", "清空数据", "Integer");

    private final String code;

    private final String value;

    private final String valueType;

    BusinessType(String code, String value, String valueType) {
        this.code = code;
        this.value = value;
        this.valueType = valueType;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public String getValueType() {
        return valueType;
    }
}
