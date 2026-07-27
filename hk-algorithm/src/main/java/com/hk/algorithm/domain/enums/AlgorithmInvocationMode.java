package com.hk.algorithm.domain.enums;

/**
 * 算法执行调用入口类型。
 *
 * @author hk
 * @date 2026-07-27 17:00:00
 */
public enum AlgorithmInvocationMode {
    /**
     * 通过 Feign 接口调用。
     */
    FEIGN,
    /**
     * 通过消息队列调用。
     */
    MQ,
    /**
     * 通过当前应用本地调用。
     */
    LOCAL
}
