package com.hk.algorithm.domain.enums;

import com.hk.common.core.exception.ServiceException;

import java.util.Locale;

/**
 * 算法本地执行文件清理策略。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
public enum AlgorithmLocalFilePolicy {

    /**
     * 无论执行成功或失败都删除本地文件。
     */
    DELETE,

    /**
     * 无论执行成功或失败都保留本地文件。
     */
    KEEP,

    /**
     * 执行成功时删除，执行失败时保留本地文件。
     */
    KEEP_ON_FAILURE;

    /**
     * 根据配置编码解析本地文件清理策略。
     *
     * @param code 配置编码
     * @return 本地文件清理策略
     */
    public static AlgorithmLocalFilePolicy fromCode(String code) {
        if (code == null || code.isBlank()) {
            return DELETE;
        }
        try {
            return valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("不支持的算法本地文件策略: " + code);
        }
    }
}
