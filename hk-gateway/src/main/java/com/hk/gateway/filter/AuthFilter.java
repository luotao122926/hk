package com.hk.gateway.filter;

import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.TokenConstants;
import com.hk.common.core.utils.JwtUtils;
import com.hk.common.core.utils.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.redis.service.RedisService;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Adds trusted user headers for valid tokens. Authentication and API whitelist
 * decisions are made by the downstream service interceptor.
 */
@Component
public class AuthFilter implements GlobalFilter, Ordered {
    @Resource
    private RedisService redisService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpRequest.Builder mutate = request.mutate();
        removeUntrustedHeaders(mutate);

        String token = getToken(request);
        if (StringUtils.isEmpty(token)) {
            return continueRequest(exchange, chain, mutate);
        }

        Claims claims = JwtUtils.parseToken(token);
        if (claims == null) {
            return continueRequest(exchange, chain, mutate);
        }

        String userKey = JwtUtils.getUserKey(claims);
        String userId = JwtUtils.getUserId(claims);
        String username = JwtUtils.getUserName(claims);
        if (StringUtils.isEmpty(userKey) || StringUtils.isEmpty(userId) || StringUtils.isEmpty(username)
                || !redisService.hasKey(CacheConstants.LOGIN_TOKEN_KEY + userKey)) {
            return continueRequest(exchange, chain, mutate);
        }

        addHeader(mutate, SecurityConstants.USER_KEY, userKey);
        addHeader(mutate, SecurityConstants.DETAILS_USER_ID, userId);
        addHeader(mutate, SecurityConstants.DETAILS_USERNAME, username);
        return continueRequest(exchange, chain, mutate);
    }

    private Mono<Void> continueRequest(ServerWebExchange exchange, GatewayFilterChain chain,
                                       ServerHttpRequest.Builder mutate) {
        return chain.filter(exchange.mutate().request(mutate.build()).build());
    }

    private void addHeader(ServerHttpRequest.Builder mutate, String name, Object value) {
        mutate.header(name, ServletUtils.urlEncode(value.toString()));
    }

    private void removeUntrustedHeaders(ServerHttpRequest.Builder mutate) {
        mutate.headers(headers -> {
            headers.remove(SecurityConstants.USER_KEY);
            headers.remove(SecurityConstants.DETAILS_USER_ID);
            headers.remove(SecurityConstants.DETAILS_USERNAME);
            headers.remove(SecurityConstants.FROM_SOURCE);
        });
    }

    private String getToken(ServerHttpRequest request) {
        String token = request.getHeaders().getFirst(SecurityConstants.AUTHORIZATION_HEADER);
        if (StringUtils.isNotEmpty(token) && token.startsWith(TokenConstants.PREFIX)) {
            return token.replaceFirst(TokenConstants.PREFIX, StringUtils.EMPTY);
        }
        return token;
    }

    @Override
    public int getOrder() {
        return -200;
    }
}
