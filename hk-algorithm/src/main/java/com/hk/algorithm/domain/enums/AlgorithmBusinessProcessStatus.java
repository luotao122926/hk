package com.hk.algorithm.domain.enums;

/**
 * 算法输出业务解析状态。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmBusinessProcessStatus {
    /**
     * 正在解析业务数据。
     */
    PROCESSING,
    /**
     * 业务数据解析成功。
     */
    SUCCESS,
    /**
     * 业务数据解析失败。
     */
    FAILED
}
