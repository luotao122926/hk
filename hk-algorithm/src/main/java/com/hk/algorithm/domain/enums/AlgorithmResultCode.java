package com.hk.algorithm.domain.enums;

/**
 * 算法最终结果编码。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmResultCode {
    /**
     * 算法正常完成。
     */
    SUCCESS,
    /**
     * 算法返回失败状态。
     */
    FAILED,
    /**
     * 算法主动取消。
     */
    CANCELLED,
    /**
     * 算法进程异常结束。
     */
    ABNORMAL_END,
    /**
     * 未在规定时间内获得终态状态文件。
     */
    STATUS_FILE_MISSING,
    /**
     * 算法执行超过配置的最大持续时间。
     */
    TIMEOUT
}
