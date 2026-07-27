package com.hk.integration.enums;

/**
 * 第三方接口中间表同步状态。
 *
 * @author hk
 * @date 2026-07-27 15:10:00
 */
public enum IntegrationStagingStatus {
    /**
     * 待同步。
     */
    PENDING,

    /**
     * 同步中。
     */
    SYNCING,

    /**
     * 同步成功。
     */
    SUCCESS,

    /**
     * 同步失败。
     */
    FAILED,

    /**
     * 已忽略。
     */
    IGNORED,

    /**
     * 重复数据。
     */
    DUPLICATED
}
