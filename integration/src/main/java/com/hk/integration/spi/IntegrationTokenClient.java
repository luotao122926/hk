package com.hk.integration.spi;

import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.model.request.IntegrationTokenRequest;
import com.hk.integration.model.response.IntegrationTokenResponse;

/**
 * 第三方 Token 调用客户端。
 *
 * @author hk
 * @date 2026-07-27 10:30:00
 */
public interface IntegrationTokenClient {
    /**
     * 获取第三方系统编码。
     *
     * @return 第三方系统编码
     */
    String getChannelCode();

    /**
     * 获取支持的鉴权类型。
     *
     * @return 鉴权类型
     */
    IntegrationAuthType getAuthType();

    /**
     * 调用第三方 Token 接口。
     *
     * @param request Token 调用请求
     * @return Token 调用响应
     */
    IntegrationTokenResponse requestToken(IntegrationTokenRequest request);
}
