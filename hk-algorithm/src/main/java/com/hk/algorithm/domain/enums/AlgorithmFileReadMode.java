package com.hk.algorithm.domain.enums;

/**
 * 算法文件读取方式。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmFileReadMode {
    /**
     * 通过输入流读取。
     */
    STREAM,
    /**
     * 通过本地共享路径读取。
     */
    LOCAL_PATH,
    /**
     * 通过临时授权地址读取。
     */
    PRESIGNED_URL,
    /**
     * 通过 Feign 文件流读取。
     */
    FEIGN_STREAM
}
