package com.hk.integration.auth;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import com.hk.common.core.config.JacksonAutoConfiguration;
import com.hk.common.core.exception.ServiceException;
import com.hk.integration.core.IntegrationStrategyRegistry;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.enums.IntegrationParameterPosition;
import com.hk.integration.model.request.IntegrationAssembledRequest;
import com.hk.integration.model.request.IntegrationTokenRequest;
import com.hk.integration.model.response.IntegrationTokenResponse;
import com.hk.integration.spi.IntegrationTokenClient;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 默认第三方接口独立鉴权服务测试。
 *
 * @author hk
 * @date 2026-08-04 16:30:00
 */
class DefaultIntegrationAuthServiceTest {

    /**
     * 验证未配置鉴权时允许访问。
     */
    @Test
    void shouldSkipInboundAuthenticationWithoutDefinition() {
        DefaultIntegrationAuthService service = createService(List.of());

        assertNull(service.verifyInbound(null, null, null, null, "POST", "/integration/inbound/demo/item"));
    }

    /**
     * 验证鉴权配置禁用时允许访问。
     */
    @Test
    void shouldSkipInboundAuthenticationWhenDefinitionDisabled() {
        DefaultIntegrationAuthService service = createService(List.of());
        IntegrationAuthDefinition authDefinition = createAuthDefinition(IntegrationAuthType.API_KEY);
        authDefinition.setEnabled(false);

        assertNull(service.verifyInbound(
                authDefinition, null, null, null, "POST", "/integration/inbound/demo/item"));
    }

    /**
     * 验证无鉴权类型允许访问。
     */
    @Test
    void shouldSkipInboundAuthenticationForNoneType() {
        DefaultIntegrationAuthService service = createService(List.of());
        IntegrationAuthDefinition authDefinition = createAuthDefinition(IntegrationAuthType.NONE);

        assertNull(service.verifyInbound(
                authDefinition, null, null, null, "POST", "/integration/inbound/demo/item"));
    }

    /**
     * 验证 API Key 未配置固定值时使用应用标识。
     */
    @Test
    void shouldUseAppKeyAsOutboundApiKey() {
        DefaultIntegrationAuthService service = createService(List.of());
        IntegrationAuthDefinition authDefinition = createAuthDefinition(IntegrationAuthType.API_KEY);
        authDefinition.setAppKey("client-api-key");
        authDefinition.setTokenName("X-API-Key");
        IntegrationAssembledRequest request = new IntegrationAssembledRequest();

        service.applyOutboundAuth(authDefinition, new IntegrationApiDefinition(), request);

        assertEquals("client-api-key", request.getHeaders().get("X-API-Key"));
    }

    /**
     * 验证签名使用标准时间戳，且无效签名不会占用随机数。
     *
     * @throws Exception 生成测试签名失败时抛出
     */
    @Test
    void shouldVerifySignatureWithoutConsumingNonceOnFailure() throws Exception {
        DefaultIntegrationAuthService service = createService(List.of());
        IntegrationAuthDefinition authDefinition = createAuthDefinition(IntegrationAuthType.SIGN);
        authDefinition.setAppSecret("sign-secret");
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String nonce = "nonce-1";
        String requestMethod = "POST";
        String requestPath = "/integration/inbound/demo/order";
        String requestBody = "{\"id\":1}";
        IntegrationAssembledRequest invalidRequest = createSignedRequest(timestamp, nonce, "invalid");

        assertEquals("签名校验失败", service.verifyInbound(authDefinition,
                invalidRequest.getHeaders(), invalidRequest.getQueries(), requestBody, requestMethod, requestPath));

        String signature = createSignature("sign-secret", requestMethod, requestPath,
                timestamp, nonce, requestBody);
        IntegrationAssembledRequest validRequest = createSignedRequest(timestamp, nonce, signature);
        assertNull(service.verifyInbound(authDefinition,
                validRequest.getHeaders(), validRequest.getQueries(), requestBody, requestMethod, requestPath));
        assertEquals("签名随机数已使用", service.verifyInbound(authDefinition,
                validRequest.getHeaders(), validRequest.getQueries(), requestBody, requestMethod, requestPath));
    }

    /**
     * 验证出站签名时间戳采用标准 epoch 秒数。
     */
    @Test
    void shouldUseEpochSecondsForOutboundSignature() {
        DefaultIntegrationAuthService service = createService(List.of());
        IntegrationAuthDefinition authDefinition = createAuthDefinition(IntegrationAuthType.SIGN);
        authDefinition.setAppSecret("sign-secret");
        IntegrationApiDefinition apiDefinition = new IntegrationApiDefinition();
        apiDefinition.setRequestMethod("POST");
        apiDefinition.setRequestPath("/orders");
        IntegrationAssembledRequest request = new IntegrationAssembledRequest();

        service.applyOutboundAuth(authDefinition, apiDefinition, request);

        long timestamp = Long.parseLong(request.getHeaders().get("X-Timestamp"));
        assertTrue(Math.abs(Instant.now().getEpochSecond() - timestamp) <= 2);
    }

    /**
     * 验证有效期内的第三方 Token 只请求一次。
     */
    @Test
    void shouldCacheThirdPartyToken() {
        CountingTokenClient tokenClient = new CountingTokenClient();
        DefaultIntegrationAuthService service = createService(List.of(tokenClient));
        IntegrationAuthDefinition authDefinition = createAuthDefinition(IntegrationAuthType.OAUTH2);
        IntegrationAssembledRequest firstRequest = new IntegrationAssembledRequest();
        IntegrationAssembledRequest secondRequest = new IntegrationAssembledRequest();

        service.applyOutboundAuth(authDefinition, new IntegrationApiDefinition(), firstRequest);
        service.applyOutboundAuth(authDefinition, new IntegrationApiDefinition(), secondRequest);

        assertEquals(1, tokenClient.getRequestCount());
        assertEquals("Bearer third-party-token", firstRequest.getHeaders().get("Authorization"));
        assertEquals("Bearer third-party-token", secondRequest.getHeaders().get("Authorization"));
    }

    /**
     * 验证重复策略键会在注册阶段失败。
     */
    @Test
    void shouldRejectDuplicateTokenClientRegistration() {
        CountingTokenClient firstClient = new CountingTokenClient();
        CountingTokenClient secondClient = new CountingTokenClient();

        assertThrows(ServiceException.class,
                () -> createService(List.of(firstClient, secondClient)));
    }

    /**
     * 创建测试鉴权服务。
     *
     * @param tokenClients 第三方 Token 客户端
     * @return 鉴权服务
     */
    private DefaultIntegrationAuthService createService(List<IntegrationTokenClient> tokenClients) {
        IntegrationStrategyRegistry registry = new IntegrationStrategyRegistry(
                List.of(), List.of(), tokenClients);
        ObjectMapper objectMapper = JsonMapper.builder()
                .addModule(JacksonAutoConfiguration.newDateModule())
                .build();
        return new DefaultIntegrationAuthService(registry, objectMapper);
    }

    /**
     * 创建测试鉴权配置。
     *
     * @param authType 鉴权类型
     * @return 鉴权配置
     */
    private IntegrationAuthDefinition createAuthDefinition(IntegrationAuthType authType) {
        IntegrationAuthDefinition definition = new IntegrationAuthDefinition();
        definition.setChannelCode("DEMO");
        definition.setAuthType(authType);
        definition.setTokenPosition(IntegrationParameterPosition.HEADER);
        definition.setTokenName("Authorization");
        definition.setAppKey("app-key");
        definition.setAppSecret("app-secret");
        definition.setEnabled(true);
        return definition;
    }

    /**
     * 创建带签名请求头的测试请求。
     *
     * @param timestamp 时间戳
     * @param nonce     随机数
     * @param signature 签名
     * @return 组装请求
     */
    private IntegrationAssembledRequest createSignedRequest(
            String timestamp,
            String nonce,
            String signature) {
        IntegrationAssembledRequest request = new IntegrationAssembledRequest();
        request.getHeaders().put("X-Timestamp", timestamp);
        request.getHeaders().put("X-Nonce", nonce);
        request.getHeaders().put("Authorization", signature);
        return request;
    }

    /**
     * 生成测试 HMAC 签名。
     *
     * @param secret        应用密钥
     * @param requestMethod 请求方法
     * @param requestPath   请求路径
     * @param timestamp     时间戳
     * @param nonce         随机数
     * @param requestBody   请求体
     * @return 十六进制签名
     * @throws Exception 初始化签名算法失败时抛出
     */
    private String createSignature(
            String secret,
            String requestMethod,
            String requestPath,
            String timestamp,
            String nonce,
            String requestBody) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String source = requestMethod + "\n" + requestPath + "\n" + timestamp + "\n" + nonce + "\n" + requestBody;
        return java.util.HexFormat.of().formatHex(mac.doFinal(source.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * 统计调用次数的第三方 Token 客户端。
     *
     * @author hk
     * @date 2026-08-04 16:30:00
     */
    private static class CountingTokenClient implements IntegrationTokenClient {

        /**
         * Token 请求次数。
         */
        private final AtomicInteger requestCount = new AtomicInteger();

        /**
         * 获取测试第三方系统编码。
         *
         * @return 第三方系统编码
         */
        @Override
        public String getChannelCode() {
            return "DEMO";
        }

        /**
         * 获取测试鉴权类型。
         *
         * @return 鉴权类型
         */
        @Override
        public IntegrationAuthType getAuthType() {
            return IntegrationAuthType.OAUTH2;
        }

        /**
         * 返回测试第三方 Token。
         *
         * @param request Token 调用请求
         * @return Token 调用响应
         */
        @Override
        public IntegrationTokenResponse requestToken(IntegrationTokenRequest request) {
            requestCount.incrementAndGet();
            IntegrationTokenResponse response = new IntegrationTokenResponse();
            response.setAccessToken("third-party-token");
            response.setTokenPrefix("Bearer");
            response.setExpireTime(LocalDateTime.now().plusMinutes(10));
            return response;
        }

        /**
         * 获取 Token 请求次数。
         *
         * @return Token 请求次数
         */
        int getRequestCount() {
            return requestCount.get();
        }
    }
}
