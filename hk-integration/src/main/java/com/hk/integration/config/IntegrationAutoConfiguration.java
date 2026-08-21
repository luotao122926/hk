package com.hk.integration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.integration.auth.DefaultIntegrationAuthService;
import com.hk.integration.auth.IntegrationAuthService;
import com.hk.integration.core.IntegrationInboundExecutor;
import com.hk.integration.core.IntegrationOutboundExecutor;
import com.hk.integration.core.IntegrationStagingDispatcher;
import com.hk.integration.core.IntegrationStrategyRegistry;
import com.hk.integration.service.IntegrationApiDefinitionService;
import com.hk.integration.service.IntegrationAuthDefinitionService;
import com.hk.integration.service.IntegrationLogRecordService;
import com.hk.integration.service.impl.IntegrationApiDefinitionServiceImpl;
import com.hk.integration.service.impl.IntegrationAuthDefinitionServiceImpl;
import com.hk.integration.service.impl.IntegrationLogRecordServiceImpl;
import com.hk.integration.spi.IntegrationInboundHandler;
import com.hk.integration.spi.IntegrationOutboundHandler;
import com.hk.integration.spi.IntegrationTokenClient;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * 第三方接口集成自动配置。
 *
 * @author hk
 * @date 2026-08-04 14:00:00
 */
@AutoConfiguration
@ComponentScan(basePackages = "com.hk.integration.controller")
@MapperScan("com.hk.integration.mapper")
public class IntegrationAutoConfiguration {

    /**
     * 创建第三方接口定义服务。
     *
     * @return 第三方接口定义服务
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationApiDefinitionServiceImpl integrationApiDefinitionService() {
        return new IntegrationApiDefinitionServiceImpl();
    }

    /**
     * 创建第三方接口鉴权配置服务。
     *
     * @return 第三方接口鉴权配置服务
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationAuthDefinitionServiceImpl integrationAuthDefinitionService() {
        return new IntegrationAuthDefinitionServiceImpl();
    }

    /**
     * 创建第三方接口访问日志服务。
     *
     * @return 第三方接口访问日志服务
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationLogRecordServiceImpl integrationLogRecordService() {
        return new IntegrationLogRecordServiceImpl();
    }

    /**
     * 创建第三方接口策略注册中心。
     *
     * @param inboundHandlers  第三方访问当前服务处理器
     * @param outboundHandlers 当前服务访问第三方处理器
     * @param tokenClients     第三方 Token 客户端
     * @return 策略注册中心
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationStrategyRegistry integrationStrategyRegistry(
            List<IntegrationInboundHandler> inboundHandlers,
            List<IntegrationOutboundHandler> outboundHandlers,
            List<IntegrationTokenClient> tokenClients) {
        return new IntegrationStrategyRegistry(inboundHandlers, outboundHandlers, tokenClients);
    }

    /**
     * 创建默认 JSON 处理器。
     *
     * @return JSON 处理器
     */
    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper integrationObjectMapper() {
        return new ObjectMapper();
    }

    /**
     * 创建默认独立鉴权服务。
     *
     * @param strategyRegistry 策略注册中心
     * @param objectMapper     JSON 处理器
     * @return 独立鉴权服务
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationAuthService integrationAuthService(
            IntegrationStrategyRegistry strategyRegistry,
            ObjectMapper objectMapper) {
        return new DefaultIntegrationAuthService(strategyRegistry, objectMapper);
    }

    /**
     * 创建中间表调度器。
     *
     * @return 中间表调度器
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationStagingDispatcher integrationStagingDispatcher() {
        return new IntegrationStagingDispatcher();
    }

    /**
     * 创建有界异步拉取任务执行器。
     *
     * @return 异步拉取任务执行器
     */
    @Bean(name = "integrationPullTaskExecutor")
    @ConditionalOnMissingBean(name = "integrationPullTaskExecutor")
    public ThreadPoolTaskExecutor integrationPullTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("integration-pull-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    /**
     * 创建第三方对外接入执行器。
     *
     * @param apiDefinitionService  接口定义服务
     * @param authDefinitionService 鉴权配置服务
     * @param authService           独立鉴权服务
     * @param logRecordService      访问日志服务
     * @param strategyRegistry      策略注册中心
     * @param stagingDispatcher     中间表调度器
     * @param objectMapper          JSON 处理器
     * @return 对外接入执行器
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationInboundExecutor integrationInboundExecutor(
            IntegrationApiDefinitionService apiDefinitionService,
            IntegrationAuthDefinitionService authDefinitionService,
            IntegrationAuthService authService,
            IntegrationLogRecordService logRecordService,
            IntegrationStrategyRegistry strategyRegistry,
            IntegrationStagingDispatcher stagingDispatcher,
            ObjectMapper objectMapper) {
        return new IntegrationInboundExecutor(apiDefinitionService, authDefinitionService, authService,
                logRecordService, strategyRegistry, stagingDispatcher, objectMapper);
    }

    /**
     * 创建主动访问第三方接口执行器。
     *
     * @param apiDefinitionService  接口定义服务
     * @param authDefinitionService 鉴权配置服务
     * @param logRecordService      访问日志服务
     * @param authService           独立鉴权服务
     * @param strategyRegistry      策略注册中心
     * @param stagingDispatcher     中间表调度器
     * @param pullTaskExecutor      异步拉取任务执行器
     * @return 主动访问执行器
     */
    @Bean
    @ConditionalOnMissingBean
    public IntegrationOutboundExecutor integrationOutboundExecutor(
            IntegrationApiDefinitionService apiDefinitionService,
            IntegrationAuthDefinitionService authDefinitionService,
            IntegrationLogRecordService logRecordService,
            IntegrationAuthService authService,
            IntegrationStrategyRegistry strategyRegistry,
            IntegrationStagingDispatcher stagingDispatcher,
            @Qualifier("integrationPullTaskExecutor") Executor pullTaskExecutor) {
        return new IntegrationOutboundExecutor(apiDefinitionService, authDefinitionService, logRecordService,
                authService, strategyRegistry, stagingDispatcher, pullTaskExecutor);
    }
}
