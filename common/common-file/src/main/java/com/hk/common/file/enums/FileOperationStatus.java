package com.hk.common.file.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 文件操作状态枚举。
 *
 * @author hk
 * @date 2026-10-27 00:00:00
 */
public enum FileOperationStatus implements BaseCodeEnum {

    /**
     * 执行成功。
     */
    SUCCESS("成功"),

    /**
     * 执行失败。
     */
    FAILURE("失败");

    /**
     * 操作状态名称。
     */
    private final String value;

    /**
     * 构造文件操作状态。
     *
     * @param value 操作状态名称
     */
    FileOperationStatus(String value) {
        this.value = value;
    }

    /**
     * 获取与现有存储值一致的操作状态编码。
     *
     * @return 操作状态编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取操作状态名称。
     *
     * @return 操作状态名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取操作状态编码的数据类型。
     *
     * @return 字符串类型标识
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
