package com.hk.integration.enums;

/**
 * 主动访问第三方接口的业务操作类型。
 *
 * @author hk
 * @date 2026-08-03 16:50:15
 */
public enum IntegrationOperationType {
    /**
     * 从第三方接口获取数据。
     */
    PULL,

    /**
     * 向第三方接口推送数据。
     */
    PUSH
}
