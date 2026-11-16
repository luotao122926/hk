package com.hk.integration.enums;

/**
 * 第三方接口执行、鉴权、任务和同步状态。
 *
 * @author hk
 * @date 2026-08-04 10:10:00
 */
public enum IntegrationStatus {
    /**
     * 等待执行。
     */
    PENDING,

    /**
     * 正在执行。
     */
    RUNNING,

    /**
     * 正在同步。
     */
    SYNCING,

    /**
     * 执行成功。
     */
    SUCCESS,

    /**
     * 执行失败。
     */
    FAILED,

    /**
     * 部分执行成功。
     */
    PARTIAL_SUCCESS,

    /**
     * 已跳过。
     */
    SKIPPED
}
