package com.hk.algorithm.domain.enums;

/**
 * 算法完成事件发送方式。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmCompletionMode {
    /**
     * 通过消息队列发送。
     */
    MQ,
    /**
     * 通过 Feign 回调发送。
     */
    FEIGN_CALLBACK,
    /**
     * 通过 Spring 本地事件发送。
     */
    LOCAL_EVENT
}
