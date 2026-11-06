package com.hk.common.file.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 文件操作类型枚举。
 *
 * @author hk
 * @date 2026-10-27 00:00:00
 */
public enum FileOperationType implements BaseCodeEnum {

    /**
     * 文件上传。
     */
    UPLOAD("上传"),

    /**
     * 文件下载。
     */
    DOWNLOAD("下载"),

    /**
     * 文件删除。
     */
    DELETE("删除"),

    /**
     * Excel 导入。
     */
    IMPORT("导入"),

    /**
     * Excel 导出。
     */
    EXPORT("导出");

    /**
     * 操作类型名称。
     */
    private final String value;

    /**
     * 构造文件操作类型。
     *
     * @param value 操作类型名称
     */
    FileOperationType(String value) {
        this.value = value;
    }

    /**
     * 获取与现有存储值一致的操作类型编码。
     *
     * @return 操作类型编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取操作类型名称。
     *
     * @return 操作类型名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取操作类型编码的数据类型。
     *
     * @return 字符串类型标识
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
