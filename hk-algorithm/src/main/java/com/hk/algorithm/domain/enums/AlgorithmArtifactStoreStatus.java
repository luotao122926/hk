package com.hk.algorithm.domain.enums;

/**
 * 算法文件制品保存状态。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmArtifactStoreStatus {
    /**
     * 文件已经保存。
     */
    STORED,
    /**
     * 文件不存在。
     */
    MISSING,
    /**
     * 文件保存失败。
     */
    FAILED
}
