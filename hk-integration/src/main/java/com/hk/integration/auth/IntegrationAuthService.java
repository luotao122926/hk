package com.hk.integration.auth;

import com.hk.integration.model.IntegrationAuthDefinition;

import java.util.Map;

/**
 * 第三方接口鉴权服务。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public interface IntegrationAuthService {
    /**
     * 校验第三方对外接入 Token。
     *
     * @param authDefinition 鉴权定义
     * @param headers 请求头参数
     * @return 鉴权错误信息，通过时返回空
     */
    String verifyInbound(IntegrationAuthDefinition authDefinition, Map<String, String> headers);

    /**
     * 构建主动访问第三方接口的请求头。
     *
     * @param authDefinition 鉴权定义
     * @return 主动访问请求头
     */
    Map<String, String> buildOutboundHeaders(IntegrationAuthDefinition authDefinition);

    /**
     * 构建主动访问第三方接口的查询参数。
     *
     * @param authDefinition 鉴权定义
     * @return 主动访问查询参数
     */
    Map<String, String> buildOutboundQueries(IntegrationAuthDefinition authDefinition);
}
