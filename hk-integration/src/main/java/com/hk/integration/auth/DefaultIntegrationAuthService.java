package com.hk.integration.auth;

import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.enums.IntegrationTokenPosition;
import com.hk.integration.model.IntegrationAuthDefinition;
import com.hk.integration.model.IntegrationTokenRequest;
import com.hk.integration.model.IntegrationTokenResponse;
import com.hk.integration.spi.IntegrationTokenClient;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 默认第三方接口鉴权服务。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class DefaultIntegrationAuthService implements IntegrationAuthService {
    /**
     * 固定 Token 请求头名称。
     */
    private static final String DEFAULT_TOKEN_HEADER = "X-Integration-Token";

    /**
     * Authorization 请求头名称。
     */
    private static final String AUTHORIZATION_HEADER = "Authorization";

    /**
     * 第三方 Token 调用客户端列表。
     */
    private final List<IntegrationTokenClient> tokenClients;

    /**
     * 创建默认第三方接口鉴权服务。
     *
     * @param tokenClients 第三方 Token 调用客户端列表
     */
    public DefaultIntegrationAuthService(List<IntegrationTokenClient> tokenClients) {
        this.tokenClients = tokenClients;
    }

    @Override
    public String verifyInbound(IntegrationAuthDefinition authDefinition, Map<String, String> headers) {
        if (authDefinition == null || !authDefinition.isEnabled() || authDefinition.getAuthType() == IntegrationAuthType.NONE) {
            return "未配置有效的接入鉴权信息";
        }
        if (authDefinition.getAuthType() != IntegrationAuthType.TOKEN && authDefinition.getAuthType() != IntegrationAuthType.API_KEY) {
            return "当前默认鉴权服务仅支持 TOKEN 和 API_KEY";
        }
        String actualToken = getHeaderIgnoreCase(headers, authDefinition.getTokenName());
        if (!StringUtils.hasText(actualToken)) {
            actualToken = getHeaderIgnoreCase(headers, DEFAULT_TOKEN_HEADER);
        }
        if (!StringUtils.hasText(actualToken)) {
            actualToken = getHeaderIgnoreCase(headers, AUTHORIZATION_HEADER);
        }
        String expectedToken = formatToken(authDefinition);
        if (!StringUtils.hasText(expectedToken) || !expectedToken.equals(actualToken)) {
            return "第三方接口 Token 校验失败";
        }
        return null;
    }

    @Override
    public Map<String, String> buildOutboundHeaders(IntegrationAuthDefinition authDefinition) {
        Map<String, String> headers = new HashMap<>();
        if (authDefinition == null || !authDefinition.isEnabled()) {
            return headers;
        }
        if (authDefinition.getTokenPosition() == IntegrationTokenPosition.HEADER) {
            headers.put(authDefinition.getTokenName(), resolveToken(authDefinition));
        }
        return headers;
    }

    @Override
    public Map<String, String> buildOutboundQueries(IntegrationAuthDefinition authDefinition) {
        Map<String, String> queries = new HashMap<>();
        if (authDefinition == null || !authDefinition.isEnabled()) {
            return queries;
        }
        if (authDefinition.getTokenPosition() == IntegrationTokenPosition.QUERY) {
            queries.put(authDefinition.getTokenName(), resolveToken(authDefinition));
        }
        return queries;
    }

    /**
     * 解析主动访问第三方接口的 Token。
     *
     * @param authDefinition 鉴权定义
     * @return Token 值
     */
    private String resolveToken(IntegrationAuthDefinition authDefinition) {
        if (StringUtils.hasText(authDefinition.getTokenValue())) {
            return formatToken(authDefinition);
        }
        IntegrationTokenResponse response = findTokenClient(authDefinition)
                .orElseThrow(() -> new IllegalArgumentException("未注册第三方 Token 调用客户端：" + authDefinition.getChannelCode()))
                .requestToken(buildTokenRequest(authDefinition));
        if (response == null || !StringUtils.hasText(response.getAccessToken())) {
            throw new IllegalArgumentException("第三方 Token 调用未返回有效 Token：" + authDefinition.getChannelCode());
        }
        if (StringUtils.hasText(response.getTokenPrefix())) {
            return response.getTokenPrefix() + " " + response.getAccessToken();
        }
        if (StringUtils.hasText(authDefinition.getTokenPrefix())) {
            return authDefinition.getTokenPrefix() + " " + response.getAccessToken();
        }
        return response.getAccessToken();
    }

    /**
     * 查找第三方 Token 调用客户端。
     *
     * @param authDefinition 鉴权定义
     * @return 第三方 Token 调用客户端
     */
    private Optional<IntegrationTokenClient> findTokenClient(IntegrationAuthDefinition authDefinition) {
        return tokenClients.stream()
                .filter(client -> authDefinition.getChannelCode().equalsIgnoreCase(client.getChannelCode()))
                .filter(client -> authDefinition.getAuthType() == client.getAuthType())
                .findFirst();
    }

    /**
     * 构建第三方 Token 调用请求。
     *
     * @param authDefinition 鉴权定义
     * @return Token 调用请求
     */
    private IntegrationTokenRequest buildTokenRequest(IntegrationAuthDefinition authDefinition) {
        IntegrationTokenRequest request = new IntegrationTokenRequest();
        request.setChannelCode(authDefinition.getChannelCode());
        request.setAppKey(authDefinition.getAppKey());
        request.setAppSecret(authDefinition.getAppSecret());
        request.setTokenUrl(authDefinition.getTokenUrl());
        request.setAuthDefinition(authDefinition);
        return request;
    }

    /**
     * 格式化 Token 值。
     *
     * @param authDefinition 鉴权定义
     * @return 格式化后的 Token 值
     */
    private String formatToken(IntegrationAuthDefinition authDefinition) {
        if (!StringUtils.hasText(authDefinition.getTokenPrefix())) {
            return authDefinition.getTokenValue();
        }
        return authDefinition.getTokenPrefix() + " " + authDefinition.getTokenValue();
    }

    /**
     * 忽略大小写读取请求头。
     *
     * @param headers 请求头集合
     * @param name 请求头名称
     * @return 请求头值
     */
    private String getHeaderIgnoreCase(Map<String, String> headers, String name) {
        if (headers == null || !StringUtils.hasText(name)) {
            return null;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (name.equalsIgnoreCase(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
