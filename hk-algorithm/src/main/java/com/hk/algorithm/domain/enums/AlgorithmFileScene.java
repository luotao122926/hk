package com.hk.algorithm.domain.enums;

/**
 * 算法文件生命周期场景。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public enum AlgorithmFileScene {
    /**
     * 算法输入文件。
     */
    INPUT,
    /**
     * 算法执行完成后的交接文件。
     */
    HANDOFF,
    /**
     * 前端下载使用的最终归档。
     */
    FINAL_ARCHIVE
}
