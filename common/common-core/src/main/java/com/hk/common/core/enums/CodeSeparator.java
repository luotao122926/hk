package com.hk.common.core.enums;

import lombok.Getter;

/**
 * 编号分隔字符白名单，只允许数据库字符串字段可存储的基础 ASCII 字符。
 *
 * @author hk
 * @date 2026-11-04 10:15:00
 */
@Getter
public enum CodeSeparator {

    /**
     * 不添加分隔字符。
     */
    NONE(""),

    /**
     * 使用短横线分隔。
     */
    HYPHEN("-"),

    /**
     * 使用下划线分隔。
     */
    UNDERSCORE("_"),

    /**
     * 使用英文句点分隔。
     */
    DOT(".");

    /**
     * 实际写入编号的分隔字符。
     *  获取分隔字符，无分隔时返回空字符串。
     */
    private final String value;

    /**
     * 创建固定分隔字符。
     *
     * @param value 白名单内的分隔字符
     */
    CodeSeparator(String value) {
        this.value = value;
    }

}
