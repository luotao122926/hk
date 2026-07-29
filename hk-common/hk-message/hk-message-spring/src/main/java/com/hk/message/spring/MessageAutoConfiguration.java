package com.hk.message.spring;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.channel.MessageChannel;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.gateway.MessageConsumeGateway;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.gateway.MessageTemplateGateway;
import com.hk.message.core.spel.MessageExpressionContextFactory;
import com.hk.message.core.spel.MessageExpressionResolver;
import com.hk.message.core.template.MessageTemplateRenderer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 消息平台 Spring 自动配置。
 *
 * @author hk
 * @date 2026-07-28 17:05:49
 */
@AutoConfiguration
@ConditionalOnClass(MessageSendAspect.class)
@EnableConfigurationProperties(LocalMessageProperties.class)
public class MessageAutoConfiguration {
    /**
     * 创建表达式上下文工厂。
     *
     * @return 上下文工厂
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageExpressionContextFactory messageExpressionContextFactory() {
        return new MessageExpressionContextFactory();
    }

    /**
     * 创建表达式解析器。
     *
     * @return 表达式解析器
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageExpressionResolver messageExpressionResolver() {
        return new MessageExpressionResolver();
    }

    /**
     * 创建模板渲染器。
     *
     * @return 模板渲染器
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageTemplateRenderer messageTemplateRenderer() {
        return new MessageTemplateRenderer();
    }

    /**
     * 创建默认消息发布器。
     *
     * @param objectMapper JSON 序列化器
     * @param channels 消息通道
     * @param templateGateway 模板网关
     * @param outboxGateway 发件箱网关
     * @param renderer 模板渲染器
     * @return 消息发布器
     */
    @Bean
    @ConditionalOnMissingBean(MessagePublisher.class)
    public DefaultMessagePublisher messagePublisher(
            ObjectMapper objectMapper,
            ObjectProvider<MessageChannel> channels,
            ObjectProvider<MessageTemplateGateway> templateGateway,
            ObjectProvider<MessageOutboxGateway> outboxGateway,
            MessageTemplateRenderer renderer) {
        return new DefaultMessagePublisher(objectMapper, channels, templateGateway, outboxGateway, renderer);
    }

    /**
     * 创建消息发送切面。
     *
     * @param factory 上下文工厂
     * @param resolver 表达式解析器
     * @param publisher 消息发布器
     * @return 消息切面
     */
    @Bean
    public MessageSendAspect messageSendAspect(
            MessageExpressionContextFactory factory,
            MessageExpressionResolver resolver,
            MessagePublisher publisher) {
        return new MessageSendAspect(factory, resolver, publisher);
    }

    /**
     * 创建消息监听注册表。
     *
     * @param consumeGateway 消费记录网关
     * @return 消息监听注册表
     */
    @Bean
    public MessageListenerRegistry messageListenerRegistry(
            ObjectMapper objectMapper,
            ObjectProvider<MessageConsumeGateway> consumeGateway) {
        return new MessageListenerRegistry(objectMapper, consumeGateway.getIfAvailable());
    }

    /**
     * 创建本地消息有界执行器。
     *
     * @param properties 本地消息通道配置
     * @return 本地消息执行器
     */
    @Bean("localMessageExecutor")
    @ConditionalOnMissingBean(name = "localMessageExecutor")
    public ThreadPoolTaskExecutor localMessageExecutor(LocalMessageProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        int corePoolSize = Math.max(1, properties.getCorePoolSize());
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(Math.max(corePoolSize, properties.getMaxPoolSize()));
        executor.setQueueCapacity(Math.max(1, properties.getQueueCapacity()));
        executor.setThreadNamePrefix("hk-message-local-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 创建 Spring 本地消息通道。
     *
     * @param eventPublisher Spring 应用事件发布器
     * @param taskExecutor 本地消息执行器
     * @return Spring 本地消息通道
     */
    @Bean("localMessageChannel")
    @ConditionalOnMissingBean(name = "localMessageChannel")
    public LocalMessageChannel localMessageChannel(
            ApplicationEventPublisher eventPublisher,
            @Qualifier("localMessageExecutor") ThreadPoolTaskExecutor taskExecutor) {
        return new LocalMessageChannel(eventPublisher, taskExecutor);
    }

    /**
     * 创建 Spring 本地消息统一监听入口。
     *
     * @param listenerRegistry 消息监听方法注册表
     * @return Spring 本地消息统一监听器
     */
    @Bean
    @ConditionalOnMissingBean
    public LocalMessageEventListener localMessageEventListener(MessageListenerRegistry listenerRegistry) {
        return new LocalMessageEventListener(listenerRegistry);
    }
}
