package com.hk.algorithm.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 算法输出业务解析结果。
 *
 * @author hk
 * @date 2026-07-27 17:20:00
 */
@Getter
@AllArgsConstructor
public class AlgorithmParseResult {
    /**
     * 业务解析是否成功。
     */
    private final boolean success;
    /**
     * 业务解析结果说明。
     */
    private final String message;
}
