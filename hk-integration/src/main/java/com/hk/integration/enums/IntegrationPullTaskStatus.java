package com.hk.integration.enums;

/**
 * 第三方接口异步拉取任务状态。
 *
 * @author hk
 * @date 2026-07-27 16:00:00
 */
public enum IntegrationPullTaskStatus {
    /**
     * 等待执行。
     */
    PENDING,

    /**
     * 执行中。
     */
    RUNNING,

    /**
     * 执行成功。
     */
    SUCCESS,

    /**
     * 执行失败。
     */
    FAILED
}
