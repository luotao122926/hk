package com.hk.gateway.config;

import com.hk.gateway.handler.SentinelFallbackHandler;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

/**
 * 网关限流配置
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
@Configuration
public class GatewayConfig {

    /**
     * 注册公共接口稳定路由，调用方无需感知当前承载服务。
     *
     * @param builder 网关路由构建器
     * @return 公共接口路由
     */
    @Bean
    public RouteLocator commonApiRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("common-api", route -> route.path("/common/**").uri("lb://system"))
                .build();
    }

    /**
     * 创建网关限流异常处理器。
     *
     * @return 网关限流异常处理器
     */
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public SentinelFallbackHandler sentinelGatewayExceptionHandler() {
        return new SentinelFallbackHandler();
    }
}
