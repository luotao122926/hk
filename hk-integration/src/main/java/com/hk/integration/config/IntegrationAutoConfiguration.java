package com.hk.integration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.integration.auth.DefaultIntegrationAuthService;
import com.hk.integration.auth.IntegrationAuthService;
import com.hk.integration.core.AbstractIntegrationStagingHandler;
import com.hk.integration.core.IntegrationInboundExecutor;
import com.hk.integration.core.IntegrationOutboundExecutor;
import com.hk.integration.core.IntegrationStagingDispatcher;
import com.hk.integration.core.IntegrationStagingHandlerRegistry;
import com.hk.integration.core.IntegrationStrategyRegistry;
import com.hk.integration.repository.InMemoryIntegrationApiDefinitionRepository;
import com.hk.integration.repository.InMemoryIntegrationAuthRepository;
import com.hk.integration.repository.InMemoryIntegrationLogRepository;
import com.hk.integration.spi.IntegrationApiDefinitionRepository;
import com.hk.integration.spi.IntegrationAuthRepository;
import com.hk.integration.spi.IntegrationInboundHandler;
import com.hk.integration.spi.IntegrationLogRepository;
import com.hk.integration.spi.IntegrationOutboundHandler;
import com.hk.integration.spi.IntegrationTokenClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import java.util.List;

/**
 * 第三方接口集成自动配置。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
@AutoConfiguration
@ComponentScan(basePackages = "com.hk.integration.controller")
public class IntegrationAutoConfiguration {
    /**
     * 创建默认接口定义仓储。
     *
     * @return 默认接口定义仓储
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationApiDefinitionRepository integrationApiDefinitionRepository() {
        return new InMemoryIntegrationApiDefinitionRepository();
    }

    /**
     * 创建默认鉴权配置仓储。
     *
     * @return 默认鉴权配置仓储
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationAuthRepository integrationAuthRepository() {
        return new InMemoryIntegrationAuthRepository();
    }

    /**
     * 创建默认日志仓储。
     *
     * @return 默认日志仓储
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationLogRepository integrationLogRepository() {
        return new InMemoryIntegrationLogRepository();
    }

    /**
     * 创建默认鉴权服务。
     *
     * @return 默认鉴权服务
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationAuthService integrationAuthService(List<IntegrationTokenClient> tokenClients) {
        return new DefaultIntegrationAuthService(tokenClients);
    }

    /**
     * 创建第三方接口策略注册中心。
     *
     * @param inboundHandlers 对外接入处理器列表
     * @param outboundHandlers 主动访问处理器列表
     * @return 第三方接口策略注册中心
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationStrategyRegistry integrationStrategyRegistry(
            List<IntegrationInboundHandler> inboundHandlers,
            List<IntegrationOutboundHandler> outboundHandlers) {
        return new IntegrationStrategyRegistry(inboundHandlers, outboundHandlers);
    }

    /**
     * 创建默认 JSON 处理器。
     *
     * @return 默认 JSON 处理器
     */
    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper integrationObjectMapper() {
        return new ObjectMapper();
    }

    /**
     * 创建第三方接口中间表处理器注册器。
     *
     * @param stagingHandlers 第三方接口中间表处理器列表
     * @return 第三方接口中间表处理器注册器
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationStagingHandlerRegistry integrationStagingHandlerRegistry(
            List<AbstractIntegrationStagingHandler<?>> stagingHandlers) {
        return new IntegrationStagingHandlerRegistry(stagingHandlers);
    }

    /**
     * 创建第三方接口中间表调度器。
     *
     * @param handlerRegistry 第三方接口中间表处理器注册器
     * @param objectMapper JSON 处理器
     * @return 第三方接口中间表调度器
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationStagingDispatcher integrationStagingDispatcher(
            IntegrationStagingHandlerRegistry handlerRegistry,
            ObjectMapper objectMapper) {
        return new IntegrationStagingDispatcher(handlerRegistry, objectMapper);
    }

    /**
     * 创建第三方对外接入执行器。
     *
     * @param apiDefinitionRepository 接口定义仓储
     * @param authRepository 鉴权配置仓储
     * @param logRepository 日志仓储
     * @param authService 鉴权服务
     * @param strategyRegistry 策略注册中心
     * @param objectMapper JSON 处理器
     * @return 第三方对外接入执行器
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationInboundExecutor integrationInboundExecutor(
            IntegrationApiDefinitionRepository apiDefinitionRepository,
            IntegrationAuthRepository authRepository,
            IntegrationLogRepository logRepository,
            IntegrationAuthService authService,
            IntegrationStrategyRegistry strategyRegistry,
            IntegrationStagingDispatcher stagingDispatcher,
            ObjectMapper objectMapper) {
        return new IntegrationInboundExecutor(
                apiDefinitionRepository,
                authRepository,
                logRepository,
                authService,
                strategyRegistry,
                stagingDispatcher,
                objectMapper
        );
    }

    /**
     * 创建主动访问第三方接口执行器。
     *
     * @param apiDefinitionRepository 接口定义仓储
     * @param authRepository 鉴权配置仓储
     * @param logRepository 日志仓储
     * @param authService 鉴权服务
     * @param strategyRegistry 策略注册中心
     * @param objectMapper JSON 处理器
     * @return 主动访问第三方接口执行器
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationOutboundExecutor integrationOutboundExecutor(
            IntegrationApiDefinitionRepository apiDefinitionRepository,
            IntegrationAuthRepository authRepository,
            IntegrationLogRepository logRepository,
            IntegrationAuthService authService,
            IntegrationStrategyRegistry strategyRegistry,
            IntegrationStagingDispatcher stagingDispatcher,
            ObjectMapper objectMapper) {
        return new IntegrationOutboundExecutor(
                apiDefinitionRepository,
                authRepository,
                logRepository,
                authService,
                strategyRegistry,
                stagingDispatcher,
                objectMapper
        );
    }
}
