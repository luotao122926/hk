package com.hk.algorithm.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.hk.common.core.exception.ServiceException;

import java.util.Locale;

/**
 * 算法业务类型，限定调用方允许提交的业务执行入口。
 *
 * @author hk
 * @date 2026-07-28 15:52:43
 */
public enum AlgorithmBusinessType {

    /**
     * 生产计划算法业务。
     */
    AP;

    /**
     * 根据外部编码解析算法业务类型。
     *
     * @param code 外部业务类型编码
     * @return 算法业务类型
     * @throws ServiceException 业务类型不受支持时抛出
     */
    @JsonCreator
    public static AlgorithmBusinessType fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new ServiceException("算法业务类型不能为空");
        }
        try {
            return valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("不支持的算法业务类型: " + code);
        }
    }

    /**
     * 获取对外传输使用的业务类型编码。
     *
     * @return 业务类型编码
     */
    @JsonValue
    public String getCode() {
        return name();
    }
}
