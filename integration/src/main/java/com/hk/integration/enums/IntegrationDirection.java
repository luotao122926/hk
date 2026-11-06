package com.hk.integration.enums;

/**
 * 第三方接口调用方向。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public enum IntegrationDirection {
    /**
     * 第三方系统主动接入本系统。
     */
    INBOUND,

    /**
     * 本系统主动访问第三方系统。
     */
    OUTBOUND
}
