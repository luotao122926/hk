package com.hk.algorithm.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.hk.common.core.exception.ServiceException;

import java.util.Locale;

/**
 * 算法输入类型，区分结构化JSON输入和文件输入。
 *
 * @author hk
 * @date 2026-08-28 10:00:00
 */
public enum AlgorithmInputType {

    /**
     * JSON结构化数据输入。
     */
    JSON,

    /**
     * 文件存储标识输入。
     */
    FILE;

    /**
     * 根据外部编码解析算法输入类型。
     *
     * @param code 外部输入类型编码
     * @return 算法输入类型
     */
    @JsonCreator
    public static AlgorithmInputType fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new ServiceException("算法输入类型不能为空");
        }
        try {
            return valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("不支持的算法输入类型: " + code);
        }
    }

    /**
     * 获取对外传输使用的输入类型编码。
     *
     * @return 输入类型编码
     */
    @JsonValue
    public String getCode() {
        return name();
    }
}
