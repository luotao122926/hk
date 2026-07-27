package com.hk.algorithm.support;

import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;

/**
 * 当前算法执行节点标识提供器。
 *
 * @author hk
 * @date 2026-07-27 17:30:00
 */
@Component
public class AlgorithmWorkerIdentity {
    /**
     * 当前执行节点唯一标识。
     */
    private final String workerId = resolveWorkerId();

    /**
     * 获取当前执行节点标识。
     *
     * @return 当前执行节点标识
     */
    public String getWorkerId() {
        return workerId;
    }

    /**
     * 生成当前执行节点标识。
     *
     * @return 当前执行节点标识
     */
    private String resolveWorkerId() {
        try {
            return InetAddress.getLocalHost().getHostAddress() + ":" + ManagementFactory.getRuntimeMXBean().getName();
        } catch (Exception exception) {
            return "unknown:" + ManagementFactory.getRuntimeMXBean().getName();
        }
    }
}
