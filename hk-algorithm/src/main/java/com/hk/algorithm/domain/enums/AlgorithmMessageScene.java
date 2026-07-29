package com.hk.algorithm.domain.enums;

/**
 * 算法消息生命周期场景。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public enum AlgorithmMessageScene {
    /**
     * 算法任务已经提交。
     */
    SUBMITTED,
    /**
     * 算法进程已经完成。
     */
    COMPLETED,
    /**
     * 唤醒同一业务类型的等待任务。
     */
    WAKEUP,
    /**
     * 发送业务处理结果提示。
     */
    NOTIFY
}
