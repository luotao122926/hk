package com.hk.integration.auth;

import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.model.request.IntegrationAssembledRequest;
import com.hk.integration.model.request.IntegrationTokenRequest;
import com.hk.integration.model.response.IntegrationTokenResponse;

import java.util.Map;

/**
 * 第三方接口独立鉴权服务。
 *
 * @author hk
 * @date 2026-08-04 14:00:00
 */
public interface IntegrationAuthService {

    /**
     * 根据当前服务鉴权配置签发 Token。
     *
     * @param authDefinition 鉴权配置
     * @param request        Token 签发请求
     * @return Token 签发结果
     */
    IntegrationTokenResponse generateToken(
            IntegrationAuthDefinition authDefinition,
            IntegrationTokenRequest request);

    /**
     * 解析当前服务签发的 Token。
     *
     * @param token Token 值
     * @return Token 声明
     */
    IntegrationTokenResponse parseToken(String token);

    /**
     * 校验访问当前服务的第三方请求。
     *
     * @param authDefinition 鉴权配置
     * @param headers        请求头
     * @param queries        查询参数
     * @param requestBody    请求体
     * @param requestMethod  请求方法
     * @param requestPath    请求路径
     * @return 鉴权错误摘要，通过时返回空
     */
    String verifyInbound(
            IntegrationAuthDefinition authDefinition,
            Map<String, String> headers,
            Map<String, String> queries,
            String requestBody,
            String requestMethod,
            String requestPath);

    /**
     * 将主动访问第三方接口所需的鉴权参数写入组装请求。
     *
     * @param authDefinition 鉴权配置
     * @param apiDefinition  接口定义
     * @param request        组装请求
     */
    void applyOutboundAuth(
            IntegrationAuthDefinition authDefinition,
            IntegrationApiDefinition apiDefinition,
            IntegrationAssembledRequest request);
}
