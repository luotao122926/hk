package com.hk.algorithm.domain.enums;

/**
 * 算法调度触发方式。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmDispatchMode {
    /**
     * 提交事务完成后直接触发调度。
     */
    DIRECT,
    /**
     * 通过消息队列唤醒调度。
     */
    MQ_WAKEUP,
    /**
     * 通过定时扫描触发调度。
     */
    POLLING
}
