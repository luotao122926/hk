package com.hk.algorithm.domain.model;

/**
 * 算法输出业务解析结果。
 *
 * @param success 业务解析是否成功。
 * @param message 业务解析结果说明。
 * @author hk
 * @date 2026-07-27 17:20:00
 */
public record AlgorithmParseResult(boolean success, String message) {
}
