package com.hk.integration.auth;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.common.core.utils.JwtUtils;
import com.hk.integration.core.IntegrationStrategyRegistry;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.enums.IntegrationParameterPosition;
import com.hk.integration.model.request.IntegrationAssembledRequest;
import com.hk.integration.model.request.IntegrationTokenRequest;
import com.hk.integration.model.response.IntegrationTokenResponse;
import io.jsonwebtoken.Claims;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 默认第三方接口独立鉴权服务。
 *
 * @author hk
 * @date 2026-08-04 14:00:00
 */
public class DefaultIntegrationAuthService implements IntegrationAuthService {

    /**
     * 默认 Token 请求头名称。
     */
    private static final String AUTHORIZATION_HEADER = "Authorization";

    /**
     * 默认 Token 类型前缀。
     */
    private static final String DEFAULT_TOKEN_PREFIX = "Bearer";

    /**
     * 签名时间戳请求头。
     */
    private static final String SIGN_TIMESTAMP_HEADER = "X-Timestamp";

    /**
     * 签名随机数请求头。
     */
    private static final String SIGN_NONCE_HEADER = "X-Nonce";

    /**
     * 默认签名请求头。
     */
    private static final String DEFAULT_SIGN_HEADER = "X-Signature";

    /**
     * 第三方系统编码声明名称。
     */
    private static final String CLAIM_CHANNEL_CODE = "integration_channel_code";

    /**
     * 客户端应用标识声明名称。
     */
    private static final String CLAIM_APP_KEY = "integration_app_key";

    /**
     * 默认 Token 有效秒数。
     */
    private static final long DEFAULT_TOKEN_VALID_SECONDS = 7200L;

    /**
     * 未返回有效期的第三方 Token 默认缓存秒数。
     */
    private static final long DEFAULT_THIRD_PARTY_TOKEN_CACHE_SECONDS = 300L;

    /**
     * 第三方 Token 提前刷新秒数。
     */
    private static final long TOKEN_REFRESH_AHEAD_SECONDS = 30L;

    /**
     * 签名允许的最大时间偏差秒数。
     */
    private static final long SIGN_MAX_SKEW_SECONDS = 300L;

    /**
     * HMAC 签名算法。
     */
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    /**
     * 第三方接口策略注册中心。
     */
    private final IntegrationStrategyRegistry strategyRegistry;

    /**
     * JSON 处理器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 第三方 Token 缓存。
     */
    private final ConcurrentHashMap<String, CachedToken> tokenCache = new ConcurrentHashMap<>();

    /**
     * 已使用签名随机数缓存。
     */
    private final ConcurrentHashMap<String, Long> nonceCache = new ConcurrentHashMap<>();

    /**
     * 创建默认第三方接口独立鉴权服务。
     *
     * @param strategyRegistry 策略注册中心
     * @param objectMapper     JSON 处理器
     */
    public DefaultIntegrationAuthService(
            IntegrationStrategyRegistry strategyRegistry,
            ObjectMapper objectMapper) {
        this.strategyRegistry = strategyRegistry;
        this.objectMapper = objectMapper;
    }

    @Override
    public IntegrationTokenResponse generateToken(
            IntegrationAuthDefinition authDefinition,
            IntegrationTokenRequest request) {
        validateIssueRequest(authDefinition, request);
        LocalDateTime issuedTime = LocalDateTime.now();
        LocalDateTime expireTime = resolveExpireTime(authDefinition, issuedTime);
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_CHANNEL_CODE, authDefinition.getChannelCode());
        claims.put(CLAIM_APP_KEY, authDefinition.getAppKey());
        claims.put(Claims.ISSUED_AT, toDate(issuedTime));
        claims.put(Claims.EXPIRATION, toDate(expireTime));

        IntegrationTokenResponse response = new IntegrationTokenResponse();
        response.setAccessToken(JwtUtils.createToken(claims));
        response.setTokenPrefix(resolveTokenPrefix(authDefinition));
        response.setExpireTime(expireTime);
        return response;
    }

    @Override
    public IntegrationTokenResponse parseToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new IllegalArgumentException("Token 不能为空");
        }
        try {
            Claims claims = JwtUtils.parseToken(removeTokenPrefix(token));
            IntegrationTokenResponse result = new IntegrationTokenResponse();
            result.setChannelCode(claims.get(CLAIM_CHANNEL_CODE, String.class));
            result.setAppKey(claims.get(CLAIM_APP_KEY, String.class));
            result.setIssuedTime(toLocalDateTime(claims.getIssuedAt()));
            result.setExpireTime(toLocalDateTime(claims.getExpiration()));
            return result;
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Token 无效或已过期", exception);
        }
    }

    @Override
    public String verifyInbound(
            IntegrationAuthDefinition authDefinition,
            Map<String, String> headers,
            Map<String, String> queries,
            String requestBody,
            String requestMethod,
            String requestPath) {
        if (authDefinition == null || !authDefinition.isEnabled()
                || authDefinition.getAuthType() == IntegrationAuthType.NONE) {
            return null;
        }
        try {
            return switch (authDefinition.getAuthType()) {
                case TOKEN, OAUTH2 -> verifyToken(authDefinition, headers, queries);
                case API_KEY -> verifyApiKey(authDefinition, headers, queries);
                case BASIC -> verifyBasic(authDefinition, headers);
                case SIGN -> verifySign(authDefinition, headers, requestBody, requestMethod, requestPath);
                case NONE -> null;
            };
        } catch (RuntimeException exception) {
            return exception.getMessage();
        }
    }

    @Override
    public void applyOutboundAuth(
            IntegrationAuthDefinition authDefinition,
            IntegrationApiDefinition apiDefinition,
            IntegrationAssembledRequest request) {
        if (authDefinition == null || !authDefinition.isEnabled()
                || authDefinition.getAuthType() == IntegrationAuthType.NONE) {
            return;
        }
        switch (authDefinition.getAuthType()) {
            case BASIC -> applyBasic(authDefinition, request);
            case SIGN -> applySign(authDefinition, apiDefinition, request);
            case API_KEY -> applyCredential(
                    authDefinition,
                    request,
                    resolveApiKey(authDefinition));
            case TOKEN, OAUTH2 -> applyCredential(
                    authDefinition,
                    request,
                    resolveOutboundCredential(authDefinition));
            default -> {
            }
        }
    }

    /**
     * 校验 Token 或 OAuth2 Bearer Token。
     *
     * @param authDefinition 鉴权配置
     * @param headers        请求头
     * @param queries        查询参数
     * @return 鉴权错误摘要，通过时返回空
     */
    private String verifyToken(
            IntegrationAuthDefinition authDefinition,
            Map<String, String> headers,
            Map<String, String> queries) {
        String actual = findCredential(authDefinition, headers, queries);
        if (!StringUtils.hasText(actual)) {
            return "请求未携带 Token";
        }
        if (StringUtils.hasText(authDefinition.getTokenValue())) {
            return secureEquals(formatToken(authDefinition.getTokenPrefix(), authDefinition.getTokenValue()), actual)
                    ? null
                    : "Token 校验失败";
        }
        IntegrationTokenResponse claims = parseToken(actual);
        if (!secureEquals(authDefinition.getChannelCode(), claims.getChannelCode())) {
            return "Token 与第三方系统不匹配";
        }
        return secureEquals(authDefinition.getAppKey(), claims.getAppKey())
                ? null
                : "Token 与客户端应用不匹配";
    }

    /**
     * 校验 API Key。
     *
     * @param authDefinition 鉴权配置
     * @param headers        请求头
     * @param queries        查询参数
     * @return 鉴权错误摘要，通过时返回空
     */
    private String verifyApiKey(
            IntegrationAuthDefinition authDefinition,
            Map<String, String> headers,
            Map<String, String> queries) {
        String expected = StringUtils.hasText(authDefinition.getTokenValue())
                ? authDefinition.getTokenValue()
                : authDefinition.getAppKey();
        return secureEquals(expected, findCredential(authDefinition, headers, queries))
                ? null
                : "API Key 校验失败";
    }

    /**
     * 校验 Basic 鉴权。
     *
     * @param authDefinition 鉴权配置
     * @param headers        请求头
     * @return 鉴权错误摘要，通过时返回空
     */
    private String verifyBasic(IntegrationAuthDefinition authDefinition, Map<String, String> headers) {
        String actual = getHeaderIgnoreCase(headers, AUTHORIZATION_HEADER);
        String expected = "Basic " + Base64.getEncoder().encodeToString(
                (authDefinition.getAppKey() + ":" + authDefinition.getAppSecret())
                        .getBytes(StandardCharsets.UTF_8));
        return secureEquals(expected, actual) ? null : "Basic 鉴权失败";
    }

    /**
     * 校验 HMAC 签名。
     *
     * @param authDefinition 鉴权配置
     * @param headers        请求头
     * @param requestBody    请求体
     * @param requestMethod  请求方法
     * @param requestPath    请求路径
     * @return 鉴权错误摘要，通过时返回空
     */
    private String verifySign(
            IntegrationAuthDefinition authDefinition,
            Map<String, String> headers,
            String requestBody,
            String requestMethod,
            String requestPath) {
        String timestamp = getHeaderIgnoreCase(headers, SIGN_TIMESTAMP_HEADER);
        String nonce = getHeaderIgnoreCase(headers, SIGN_NONCE_HEADER);
        String signature = getHeaderIgnoreCase(headers, resolveSignHeader(authDefinition));
        if (!StringUtils.hasText(timestamp) || !StringUtils.hasText(nonce) || !StringUtils.hasText(signature)) {
            return "签名参数不完整";
        }
        long timestampSeconds = Long.parseLong(timestamp);
        long nowSeconds = Instant.now().getEpochSecond();
        if (Math.abs(nowSeconds - timestampSeconds) > SIGN_MAX_SKEW_SECONDS) {
            return "签名已过期";
        }
        cleanupExpiredNonces(nowSeconds);
        String nonceKey = authDefinition.getChannelCode() + ":" + nonce;
        if (nonceCache.containsKey(nonceKey)) {
            return "签名随机数已使用";
        }
        String expected = createSignature(authDefinition.getAppSecret(), requestMethod, requestPath,
                timestamp, nonce, requestBody);
        if (!secureEquals(expected, signature)) {
            return "签名校验失败";
        }
        return nonceCache.putIfAbsent(nonceKey, nowSeconds) == null
                ? null
                : "签名随机数已使用";
    }

    /**
     * 将 Basic 鉴权写入请求头。
     *
     * @param authDefinition 鉴权配置
     * @param request        组装请求
     */
    private void applyBasic(IntegrationAuthDefinition authDefinition, IntegrationAssembledRequest request) {
        String value = Base64.getEncoder().encodeToString(
                (authDefinition.getAppKey() + ":" + authDefinition.getAppSecret())
                        .getBytes(StandardCharsets.UTF_8));
        request.getHeaders().put(AUTHORIZATION_HEADER, "Basic " + value);
    }

    /**
     * 将 HMAC 签名写入请求头。
     *
     * @param authDefinition 鉴权配置
     * @param apiDefinition  接口定义
     * @param request        组装请求
     */
    private void applySign(
            IntegrationAuthDefinition authDefinition,
            IntegrationApiDefinition apiDefinition,
            IntegrationAssembledRequest request) {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String nonce = UUID.randomUUID().toString();
        String body = toJson(request.getBody());
        String signature = createSignature(authDefinition.getAppSecret(), apiDefinition.getRequestMethod(),
                apiDefinition.getRequestPath(), timestamp, nonce, body);
        request.getHeaders().put(SIGN_TIMESTAMP_HEADER, timestamp);
        request.getHeaders().put(SIGN_NONCE_HEADER, nonce);
        request.getHeaders().put(resolveSignHeader(authDefinition), signature);
    }

    /**
     * 将普通凭证写入配置指定位置。
     *
     * @param authDefinition 鉴权配置
     * @param request        组装请求
     * @param credential     凭证值
     */
    private void applyCredential(
            IntegrationAuthDefinition authDefinition,
            IntegrationAssembledRequest request,
            String credential) {
        String name = StringUtils.hasText(authDefinition.getTokenName())
                ? authDefinition.getTokenName()
                : AUTHORIZATION_HEADER;
        if (authDefinition.getTokenPosition() == IntegrationParameterPosition.QUERY) {
            request.getQueries().put(name, credential);
        } else if (authDefinition.getTokenPosition() == IntegrationParameterPosition.BODY) {
            request.getBody().put(name, credential);
        } else {
            request.getHeaders().put(name, credential);
        }
    }

    /**
     * 获取主动访问第三方接口使用的凭证。
     *
     * @param authDefinition 鉴权配置
     * @return 格式化后的凭证
     */
    private String resolveOutboundCredential(IntegrationAuthDefinition authDefinition) {
        if (StringUtils.hasText(authDefinition.getTokenValue())) {
            return formatToken(authDefinition.getTokenPrefix(), authDefinition.getTokenValue());
        }
        String cacheKey = authDefinition.getChannelCode().toUpperCase(Locale.ROOT)
                + ":" + authDefinition.getAuthType().name();
        CachedToken cachedToken = tokenCache.compute(cacheKey, (key, current) -> {
            if (current != null && current.isValid()) {
                return current;
            }
            IntegrationTokenResponse response = strategyRegistry
                    .findTokenClient(authDefinition.getChannelCode(), authDefinition.getAuthType())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "未注册第三方 Token 客户端：" + cacheKey))
                    .requestToken(buildTokenRequest(authDefinition));
            if (response == null || !StringUtils.hasText(response.getAccessToken())) {
                throw new IllegalArgumentException("第三方 Token 接口未返回有效 Token：" + cacheKey);
            }
            LocalDateTime expireTime = response.getExpireTime() == null
                    ? LocalDateTime.now().plusSeconds(DEFAULT_THIRD_PARTY_TOKEN_CACHE_SECONDS)
                    : response.getExpireTime();
            return new CachedToken(
                    formatToken(response.getTokenPrefix(), response.getAccessToken()),
                    expireTime);
        });
        return cachedToken.getValue();
    }

    /**
     * 获取 API Key 鉴权值。
     *
     * @param authDefinition 鉴权配置
     * @return API Key 值
     */
    private String resolveApiKey(IntegrationAuthDefinition authDefinition) {
        String value = StringUtils.hasText(authDefinition.getTokenValue())
                ? authDefinition.getTokenValue()
                : authDefinition.getAppKey();
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException("API Key 不能为空");
        }
        return value;
    }

    /**
     * 构建第三方 Token 请求。
     *
     * @param authDefinition 鉴权配置
     * @return 第三方 Token 请求
     */
    private IntegrationTokenRequest buildTokenRequest(IntegrationAuthDefinition authDefinition) {
        IntegrationTokenRequest request = new IntegrationTokenRequest();
        request.setChannelCode(authDefinition.getChannelCode());
        request.setAppKey(authDefinition.getAppKey());
        request.setAppSecret(authDefinition.getAppSecret());
        request.setTokenUrl(authDefinition.getTokenUrl());
        return request;
    }

    /**
     * 查找请求携带的凭证。
     *
     * @param authDefinition 鉴权配置
     * @param headers        请求头
     * @param queries        查询参数
     * @return 凭证值
     */
    private String findCredential(
            IntegrationAuthDefinition authDefinition,
            Map<String, String> headers,
            Map<String, String> queries) {
        String name = StringUtils.hasText(authDefinition.getTokenName())
                ? authDefinition.getTokenName()
                : AUTHORIZATION_HEADER;
        if (authDefinition.getTokenPosition() == IntegrationParameterPosition.QUERY) {
            return queries == null ? null : queries.get(name);
        }
        String value = getHeaderIgnoreCase(headers, name);
        return StringUtils.hasText(value) ? value : getHeaderIgnoreCase(headers, AUTHORIZATION_HEADER);
    }

    /**
     * 校验 Token 签发请求。
     *
     * @param authDefinition 鉴权配置
     * @param request        Token 签发请求
     */
    private void validateIssueRequest(
            IntegrationAuthDefinition authDefinition,
            IntegrationTokenRequest request) {
        if (authDefinition == null || !authDefinition.isEnabled()) {
            throw new IllegalArgumentException("未配置有效的 Token 签发信息");
        }
        if (authDefinition.getAuthType() != IntegrationAuthType.TOKEN
                && authDefinition.getAuthType() != IntegrationAuthType.OAUTH2) {
            throw new IllegalArgumentException("当前鉴权类型不支持签发 Token");
        }
        if (request == null
                || !secureEquals(authDefinition.getAppKey(), request.getAppKey())
                || !secureEquals(authDefinition.getAppSecret(), request.getAppSecret())) {
            throw new IllegalArgumentException("客户端应用标识或应用密钥错误");
        }
    }

    /**
     * 创建 HMAC 签名。
     *
     * @param secret        应用密钥
     * @param requestMethod 请求方法
     * @param requestPath   请求路径
     * @param timestamp     时间戳
     * @param nonce         随机数
     * @param requestBody   请求体
     * @return 十六进制签名
     */
    private String createSignature(
            String secret,
            String requestMethod,
            String requestPath,
            String timestamp,
            String nonce,
            String requestBody) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            String source = normalizeText(requestMethod) + "\n" + normalizeText(requestPath) + "\n"
                    + timestamp + "\n" + nonce + "\n" + normalizeText(requestBody);
            return java.util.HexFormat.of().formatHex(mac.doFinal(source.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalArgumentException("生成接口签名失败", exception);
        }
    }

    /**
     * 清理过期签名随机数。
     *
     * @param nowSeconds 当前时间戳秒数
     */
    private void cleanupExpiredNonces(long nowSeconds) {
        nonceCache.entrySet().removeIf(entry -> nowSeconds - entry.getValue() > SIGN_MAX_SKEW_SECONDS);
    }

    /**
     * 获取签名请求头名称。
     *
     * @param authDefinition 鉴权配置
     * @return 签名请求头名称
     */
    private String resolveSignHeader(IntegrationAuthDefinition authDefinition) {
        return StringUtils.hasText(authDefinition.getTokenName())
                ? authDefinition.getTokenName()
                : DEFAULT_SIGN_HEADER;
    }

    /**
     * 获取 Token 实际过期时间。
     *
     * @param authDefinition 鉴权配置
     * @param issuedTime     签发时间
     * @return 过期时间
     */
    private LocalDateTime resolveExpireTime(
            IntegrationAuthDefinition authDefinition,
            LocalDateTime issuedTime) {
        return authDefinition.getExpireTime() != null && authDefinition.getExpireTime().isAfter(issuedTime)
                ? authDefinition.getExpireTime()
                : issuedTime.plusSeconds(DEFAULT_TOKEN_VALID_SECONDS);
    }

    /**
     * 获取 Token 类型前缀。
     *
     * @param authDefinition 鉴权配置
     * @return Token 类型前缀
     */
    private String resolveTokenPrefix(IntegrationAuthDefinition authDefinition) {
        return StringUtils.hasText(authDefinition.getTokenPrefix())
                ? authDefinition.getTokenPrefix()
                : DEFAULT_TOKEN_PREFIX;
    }

    /**
     * 格式化 Token。
     *
     * @param prefix Token 类型前缀
     * @param value  Token 值
     * @return 格式化后的 Token
     */
    private String formatToken(String prefix, String value) {
        return StringUtils.hasText(prefix) ? prefix + " " + value : value;
    }

    /**
     * 去除 Token 类型前缀。
     *
     * @param token 原始 Token
     * @return Token 值
     */
    private String removeTokenPrefix(String token) {
        String normalized = token.trim();
        int separatorIndex = normalized.indexOf(' ');
        return separatorIndex < 0 ? normalized : normalized.substring(separatorIndex + 1).trim();
    }

    /**
     * 使用固定耗时方式比较凭证。
     *
     * @param expected 预期值
     * @param actual   实际值
     * @return 是否一致
     */
    private boolean secureEquals(String expected, String actual) {
        if (!StringUtils.hasText(expected) || !StringUtils.hasText(actual)) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 忽略大小写读取请求头。
     *
     * @param headers 请求头
     * @param name    请求头名称
     * @return 请求头值
     */
    private String getHeaderIgnoreCase(Map<String, String> headers, String name) {
        if (headers == null || !StringUtils.hasText(name)) {
            return null;
        }
        return headers.entrySet().stream()
                .filter(entry -> name.equalsIgnoreCase(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    /**
     * 将对象转换为 JSON。
     *
     * @param value 待转换对象
     * @return JSON 字符串
     */
    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("生成签名请求体失败", exception);
        }
    }

    /**
     * 将空文本转换为空字符串。
     *
     * @param value 原始文本
     * @return 非空文本
     */
    private String normalizeText(String value) {
        return value == null ? "" : value;
    }

    /**
     * 将本地时间转换为日期。
     *
     * @param value 本地时间
     * @return 日期
     */
    private Date toDate(LocalDateTime value) {
        return Date.from(value.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 将日期转换为本地时间。
     *
     * @param value 日期
     * @return 本地时间
     */
    private LocalDateTime toLocalDateTime(Date value) {
        return value == null ? null : LocalDateTime.ofInstant(value.toInstant(), ZoneId.systemDefault());
    }

    /**
     * 第三方 Token 缓存项。
     *
     * @author hk
     * @date 2026-08-04 14:00:00
     */
    private static class CachedToken {

        /**
         * 格式化后的 Token。
         */
        private final String value;

        /**
         * Token 过期时间。
         */
        private final LocalDateTime expireTime;

        /**
         * 创建第三方 Token 缓存项。
         *
         * @param value      Token 值
         * @param expireTime 过期时间
         */
        CachedToken(String value, LocalDateTime expireTime) {
            this.value = value;
            this.expireTime = expireTime;
        }

        /**
         * 获取 Token 值。
         *
         * @return Token 值
         */
        String getValue() {
            return value;
        }

        /**
         * 判断缓存是否仍然有效。
         *
         * @return 是否有效
         */
        boolean isValid() {
            return expireTime != null
                    && expireTime.isAfter(LocalDateTime.now().plusSeconds(TOKEN_REFRESH_AHEAD_SECONDS));
        }
    }
}
